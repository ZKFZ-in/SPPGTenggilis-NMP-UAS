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

if(isset($_POST['id']) && isset($_POST['user_id'])){
        $id = (int) $_POST['id'];
        $user_id = (int) $_POST['user_id'];

        $query = "delete from transactions where id = ? and user_id = ?";

        $stmt = $connect->prepare($query);
        $stmt->bind_param("ii", $id, $user_id);
        $stmt->execute();

        if($stmt->affected_rows > 0){
            echo json_encode(array("result"=>"SUCCESS", "message"=>"Transaction deleted successfully"));
        } else {
            echo json_encode(array("result"=>"ERROR", "message"=>"No transaction found with the given id and user_id."));
        }
    }
else{
    echo json_encode(array("result"=>"ERROR", "message"=>"Transaction Failed to delete. Please check the input parameters."));
}
?>