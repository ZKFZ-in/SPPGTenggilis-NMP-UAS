<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=utf-8");
try {
    $c = new mysqli("localhost", "root", "", "uas_nmp");
} catch (Exception $e) {
    $info = array(
        "result" => "Error",
        "message" => $e->getMessage()
    );
    echo json_encode($info);
    die();
}

if (
    isset($_POST['id']) && isset($_POST['user_id']) && isset($_POST['title']) &&
    isset($_POST['category']) && isset($_POST['type']) && isset($_POST['amount']) &&
    isset($_POST['transaction_date'])
) {
    $id               = (int) $_POST['id'];
    $user_id          = (int) $_POST['user_id'];
    $title            = $_POST['title'];
    $category         = $_POST['category'];
    $type             = $_POST['type'];
    $amount           = (double) $_POST['amount'];
    $transaction_date = $_POST['transaction_date'];
    $is_recurring     = (int) ($_POST['is_recurring'] ?? 0);
    $is_split_bill    = (int) ($_POST['is_split_bill'] ?? 0);
    $friend_phone     = $_POST['friend_phone'] ?? '';
    $split_amount     = (double) ($_POST['split_amount'] ?? 0);
    $receipt_photo    = (!empty($_POST['receipt_photo'])) ? $_POST['receipt_photo'] : null;

    $sql = "UPDATE transactions 
            SET title = ?, category = ?, type = ?, amount = ?, transaction_date = ?, 
                is_recurring = ?, is_split_bill = ?, friend_phone = ?, split_amount = ?, receipt_photo = ? 
            WHERE id = ? AND user_id = ?";
    $stmt = $c->prepare($sql);
    $stmt->bind_param(
        "sssdsiisdsii",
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
    $stmt->execute();

    $info = array(
        "result" => "SUCCESS",
        "message" => "Transaction updated successfully"
    );
    echo json_encode($info);
} else {
    $info = array("result" => "ERROR", "message" => "Transaction Failed to update. Please check the input parameters.");
    echo json_encode($info);
}
?>