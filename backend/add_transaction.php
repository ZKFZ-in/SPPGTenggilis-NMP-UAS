<?php
header('Access-Control-Allow-Origin: *');
header('Content-Type: application/json; charset=utf-8');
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

if (
    isset($_POST['user_id']) &&
    isset($_POST['title']) &&
    isset($_POST['category']) &&
    isset($_POST['type']) &&
    isset($_POST['amount']) &&
    isset($_POST['transaction_date'])
) {
    $user_id = (int) $_POST['user_id'];
    $title = $_POST['title'];
    $category = $_POST['category'];
    $type = $_POST['type'];
    $amount = (float) $_POST['amount'];
    $transaction_date = $_POST['transaction_date'];
    $is_recurring = isset($_POST['is_recurring']) ? (int) $_POST['is_recurring'] : 0;
    $is_split_bill = isset($_POST['is_split_bill']) ? (int) $_POST['is_split_bill'] : 0;
    $friend_phone = isset($_POST['friend_phone']) ? $_POST['friend_phone'] : '';
    $split_amount = isset($_POST['split_amount']) ? (float) $_POST['split_amount'] : 0;
    $receipt_photo = (!empty($_POST['receipt_photo'])) ? $_POST['receipt_photo'] : null;

    $sql = 'INSERT INTO transactions 
            (user_id, title, category, type, amount, transaction_date, is_recurring, is_split_bill, friend_phone, split_amount, receipt_photo) 
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)';
    $stmt = $c->prepare($sql);
    $stmt->bind_param(
        'isssdsiisds',
        $user_id,
        $title,
        $category,
        $type,
        $amount,
        $transaction_date,
        $is_recurring,
        $is_split_bill,
        $friend_phone,
        $split_amount,
        $receipt_photo
    );

    if ($stmt->execute()) {
        if (strtolower($type) == 'income') {
            $sql_bal = 'UPDATE users SET current_balance = current_balance + ? WHERE id = ?';
        } else {
            $sql_bal = 'UPDATE users SET current_balance = current_balance - ? WHERE id = ?';
        }
        $stmt_bal = $c->prepare($sql_bal);
        $stmt_bal->bind_param('di', $amount, $user_id);
        $stmt_bal->execute();

        $info = array(
            'result' => 'SUCCESS',
            'message' => 'Transaction added successfully'
        );
    } else {
        $info = array('result' => 'ERROR', 'message' => $stmt->error);
    }
    echo json_encode($info);
} else {
    $info = array('result' => 'ERROR', 'message' => 'Failed to add transaction. Please check the input parameters.');
    echo json_encode($info);
}
?>