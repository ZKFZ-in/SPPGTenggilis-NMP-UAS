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

if (isset($_POST['user_id']) && isset($_POST['current_balance']) && isset($_POST['next_payday_date'])) {
    $user_id = (int) $_POST['user_id'];
    $current_balance = (float) $_POST['current_balance'];
    $next_payday_date = $_POST['next_payday_date'];

    $sql_old = 'SELECT current_balance FROM users WHERE id = ?';
    $stmt_old = $c->prepare($sql_old);
    $stmt_old->bind_param('i', $user_id);
    $stmt_old->execute();
    $res_old = $stmt_old->get_result();

    if ($res_old->num_rows == 0) {
        echo json_encode(array('result' => 'ERROR', 'message' => 'User not found'));
        die();
    }

    $row_old = $res_old->fetch_assoc();
    $old_balance = (float) $row_old['current_balance'];

    $sql = 'UPDATE users SET current_balance = ?, next_payday_date = ? WHERE id = ?';
    $stmt = $c->prepare($sql);
    $stmt->bind_param('dsi', $current_balance, $next_payday_date, $user_id);

    if ($stmt->execute()) {
        $selisih = $current_balance - $old_balance;
        if ($selisih != 0) {
            if ($selisih > 0) {
                $type = 'Income';
                $amount = $selisih;
            } else {
                $type = 'Expense';
                $amount = abs($selisih);
            }

            $title = 'Penyesuaian Saldo';
            $category = 'Penyesuaian Saldo';
            $today = date('Y-m-d');

            $sql_tx = "INSERT INTO transactions 
                        (user_id, title, category, type, amount, transaction_date, is_recurring, is_split_bill, friend_phone, split_amount, receipt_photo) 
                        VALUES (?, ?, ?, ?, ?, ?, 0, 0, '', 0, NULL)";
            $stmt_tx = $c->prepare($sql_tx);
            $stmt_tx->bind_param('isssds', $user_id, $title, $category, $type, $amount, $today);
            $stmt_tx->execute();
        }

        $info = array(
            'result' => 'SUCCESS',
            'message' => 'survival updated'
        );
    } else {
        $info = array(
            'result' => 'ERROR',
            'message' => 'Execute gagal: ' . $stmt->error
        );
    }
    echo json_encode($info);
} else {
    $info = array('result' => 'ERROR', 'message' => 'user_id, current_balance, and next_payday_date are required');
    echo json_encode($info);
}
?>