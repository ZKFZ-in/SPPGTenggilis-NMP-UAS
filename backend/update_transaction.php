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
    isset($_POST['id']) &&
    isset($_POST['user_id']) &&
    isset($_POST['title']) &&
    isset($_POST['category']) &&
    isset($_POST['type']) &&
    isset($_POST['amount']) &&
    isset($_POST['transaction_date'])
) {
    $id = (int) $_POST['id'];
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

    $sql_old = 'SELECT type, amount FROM transactions WHERE id = ? AND user_id = ?';
    $stmt_old = $c->prepare($sql_old);
    $stmt_old->bind_param('ii', $id, $user_id);
    $stmt_old->execute();
    $res_old = $stmt_old->get_result();

    if ($res_old->num_rows == 0) {
        echo json_encode(array('result' => 'ERROR', 'message' => 'No transaction found with the given id and user_id.'));
        die();
    }

    $old = $res_old->fetch_assoc();
    $old_effect = (strtolower($old['type']) == 'income') ? (float) $old['amount'] : -(float) $old['amount'];
    $new_effect = (strtolower($type) == 'income') ? $amount : -$amount;
    $delta = $new_effect - $old_effect;

    $sql = 'UPDATE transactions 
            SET title = ?, category = ?, type = ?, amount = ?, transaction_date = ?, 
                is_recurring = ?, is_split_bill = ?, friend_phone = ?, split_amount = ?, receipt_photo = ? 
            WHERE id = ? AND user_id = ?';
    $stmt = $c->prepare($sql);
    $stmt->bind_param(
        'sssdsiisdsii',
        $title,
        $category,
        $type,
        $amount,
        $transaction_date,
        $is_recurring,
        $is_split_bill,
        $friend_phone,
        $split_amount,
        $receipt_photo,
        $id,
        $user_id
    );

    if ($stmt->execute()) {
        if ($delta != 0) {
            $sql_bal = 'UPDATE users SET current_balance = current_balance + ? WHERE id = ?';
            $stmt_bal = $c->prepare($sql_bal);
            $stmt_bal->bind_param('di', $delta, $user_id);
            $stmt_bal->execute();
        }

        $info = array(
            'result' => 'SUCCESS',
            'message' => 'Transaction updated successfully'
        );
    } else {
        $info = array('result' => 'ERROR', 'message' => $stmt->error);
    }
    echo json_encode($info);
} else {
    $info = array('result' => 'ERROR', 'message' => 'Transaction Failed to update. Please check the input parameters.');
    echo json_encode($info);
}
?>