<?php
header('Access-Control-Allow-Origin: *');
header('Content-Type: application/json; charset=utf-8');
date_default_timezone_set('Asia/Jakarta');
try {
    $c = new mysqli('localhost', 'root', '', 'uas_nmp');
} catch (Exception $e) {
    $info = array(
        'result' => 'Error',
        'message' => $e->getMessage()
    );
    echo json_encode($info);
    die();
}

if (isset($_POST['user_id'])) {
    $user_id = (int) $_POST['user_id'];

    $sql = 'SELECT id, full_name, current_balance, next_payday_date FROM users WHERE id = ?';
    $stmt = $c->prepare($sql);
    $stmt->bind_param('i', $user_id);
    $stmt->execute();
    $result = $stmt->get_result();
    $array = array();

    if ($result->num_rows > 0) {
        while ($row = $result->fetch_assoc()) {
            $sql2 = "SELECT 
                        COALESCE(SUM(CASE WHEN type = 'Income' THEN amount ELSE 0 END), 0) AS total_income,
                        COALESCE(SUM(CASE WHEN type = 'Expense' THEN amount ELSE 0 END), 0) AS total_expense,
                        COALESCE(SUM(CASE WHEN category = 'Investasi' THEN amount ELSE 0 END), 0) AS total_investment
                     FROM transactions
                     WHERE user_id = $user_id;";
            $stmt2 = $c->prepare($sql2);
            $stmt2->execute();
            $result2 = $stmt2->get_result();
            $summary = $result2->fetch_assoc();

            $sql3 = "SELECT COALESCE(SUM(current_amount), 0) AS total_savings
                     FROM goals
                     WHERE user_id = $user_id;";
            $stmt3 = $c->prepare($sql3);
            $stmt3->execute();
            $result3 = $stmt3->get_result();
            $goalSummary = $result3->fetch_assoc();

            $balance = (float) $row['current_balance'];
            $expense = (float) $summary['total_expense'];
            $payday = $row['next_payday_date'];

            $days_remaining = 1;
            if (!empty($payday)) {
                $today = new DateTime(date('Y-m-d'));
                $target = new DateTime($payday);
                if ($target > $today) {
                    $diff = $today->diff($target)->days;
                    $days_remaining = max(1, (int) $diff);
                }
            }

            $daily_limit = ($balance > 0) ? round($balance / $days_remaining, 0) : 0;
            $total_pool = $balance + $expense;
            $target_sultan_per_hari = 100000;

            if ($daily_limit <= 0 || $days_remaining <= 0) {
                $health_percent = 0;
            } else {
                $health_percent = (int) round(($daily_limit / $target_sultan_per_hari) * 100);
                if ($health_percent > 100) {
                    $health_percent = 100;
                }
            }

            if ($health_percent >= 70) {
                $survival_status = 'Mode Sultan';
            } elseif ($health_percent >= 35) {
                $survival_status = 'Masih Aman';
            } else {
                $survival_status = 'Mode Kritis';
            }

            $row['total_income'] = (float) $summary['total_income'];
            $row['total_expense'] = $expense;
            $row['total_savings'] = (float) $goalSummary['total_savings'];
            $row['total_investment'] = (float) $summary['total_investment'];
            $row['days_remaining'] = $days_remaining;
            $row['daily_limit'] = $daily_limit;
            $row['health_percent'] = $health_percent;
            $row['survival_status'] = $survival_status;

            $array[] = $row;
        }
        echo json_encode(array('result' => 'SUCCESS', 'data' => $array));
    } else {
        echo json_encode(array('result' => 'ERROR', 'message' => 'No data found'));
        die();
    }
} else {
    $info = array('result' => 'ERROR', 'message' => 'user_id is required');
    echo json_encode($info);
}
?>