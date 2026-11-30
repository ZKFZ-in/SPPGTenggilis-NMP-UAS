<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=utf-8");

try {
    $c = new mysqli("localhost", "root", "", "uas_nmp");
} catch (Exception $e) {
    $info = array(
        "result" => "ERROR",
        "message" => $e->getMessage()
    );
    echo json_encode($info);
    die();
}

if (isset($_POST['user_id'])) {
    $user_id = (int) $_POST['user_id'];

    $sqlUser = "SELECT current_balance FROM users WHERE id = ?";
    $stmtUser = $c->prepare($sqlUser);
    $stmtUser->bind_param("i", $user_id);
    $stmtUser->execute();
    $resUser = $stmtUser->get_result();

    if ($resUser->num_rows == 0) {
        $info = array("result" => "ERROR", "message" => "User tidak ditemukan");
        echo json_encode($info);
        die();
    }

    $userRow = $resUser->fetch_assoc();
    $current_balance = (double) $userRow['current_balance'];

    $sql = "SELECT b.id, b.user_id, b.category, b.limit_amount,
                   COALESCE(SUM(t.amount), 0) AS spent_amount
            FROM budgets b
            LEFT JOIN transactions t
                   ON t.user_id = b.user_id
                  AND t.category = b.category
                  AND t.type = 'Expense'
            WHERE b.user_id = ?
            GROUP BY b.id, b.user_id, b.category, b.limit_amount
            ORDER BY b.id ASC";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("i", $user_id);
    $stmt->execute();
    $result = $stmt->get_result();
    $array = array();

    while ($row = $result->fetch_assoc()) {
        $row['id'] = (int) $row['id'];
        $row['user_id'] = (int) $row['user_id'];
        $row['limit_amount'] = (double) $row['limit_amount'];
        $row['spent_amount'] = (double) $row['spent_amount'];
        $array[] = $row;
    }

    echo json_encode(array(
        "result" => "SUCCESS",
        "current_balance" => $current_balance,
        "data" => $array
    ));
} else {
    $info = array("result" => "ERROR", "message" => "user_id is required");
    echo json_encode($info);
}
?>