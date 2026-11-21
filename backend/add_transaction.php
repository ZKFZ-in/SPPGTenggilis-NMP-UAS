<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=utf-8");
mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);

try{
    $connect = new mysqli("localhost", "root", "", "uas_nmp");
}
catch(Exception $e){
    $info = array("result" => "ERROR", "message" => $e->getMessage());
    echo json_encode($info);
    die();
}

$connect -> set_charset("UTF8");

if(isset($_POST['id']) && isset($_POST['user_id']) && isset($_POST['title']) && isset($_POST['category']) && isset($_POST['type']) 
    && isset($_POST['amount']) && isset($_POST['transaction_date'])){
        $id = (int) $_POST['id'];
        $user_id = (int) $_POST['user_id'];
        $title = $_POST['title'];
        $category = $_POST['category'];
        $type = $_POST['type'];
        $amount = (double) $_POST['amount'];
        $transaction_date = $_POST['transaction_date'];
        $is_recurring     = (int) ($_POST['is_recurring'] ?? 0);
        $is_split_bill    = (int) ($_POST['is_split_bill'] ?? 0);
        $friend_phone     = $_POST['friend_phone'] ?? '';
        $split_amount     = (double) ($_POST['split_amount'] ?? 0);
        $receipt_photo    = (isset($_POST['receipt_photo']) && $_POST['receipt_photo'] != '');

        $query = "Insert into transactions (user_id, title, category, type, amount, transaction_date, is_recurring, is_split_bill, friend_phone, split_amount, receipt_photo)
        values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        $stmt = $connect->prepare($query);
        $stmt->bind_param("sssdsiissii", $title, $category, $type, $amount, $transaction_date,
        $is_recurring, $is_split_bill, $friend_phone, $split_amount, $receipt_photo, $id, $user_id);
        $stmt->execute();
        $result = $stmt->get_result();

        echo json_encode(array("result"=>"SUCCESS", "Transaction added successfully"));
    }
else{
    echo json_encode(array("result"=>"ERROR", "message"=>"Failed to add transaction. Please check the input parameters."));
}
?>