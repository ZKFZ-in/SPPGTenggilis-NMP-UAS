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

if(isset($_GET['id'])){
        $id = (int) $_GET['id'];
        $query = "SELECT * FROM transactions WHERE user_id = ? order by transaction_date desc";
        $stmt = $connect->prepare($query);
        $stmt->bind_param("i", $id);
        $stmt->execute();
        $result = $stmt->get_result();

        $array = array();
        while($row = $result->fetch_assoc()){
            $array[] = $row;
        }

        echo json_encode(array("result"=>"SUCCESS", "data"=>$array));
    }
else{
    echo json_encode(array("result"=>"ERROR", "message"=>"user id not found"));
}
?>