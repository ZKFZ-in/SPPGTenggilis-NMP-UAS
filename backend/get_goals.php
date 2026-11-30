<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=utf-8");

try {
    $c = new mysqli("localhost", "root", "", "uas_nmp");
} catch (Exception $e) {
    echo json_encode(array("result" => "ERROR", "message" => $e->getMessage()));
    die();
}

if (isset($_POST['user_id'])) {
    $user_id = (int)$_POST['user_id'];

    $sql = "SELECT id, user_id, title, target_amount, current_amount, image_url
            FROM goals
            WHERE user_id = ?
            ORDER BY id DESC";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("i", $user_id);
    $stmt->execute();$result = $stmt->get_result();$array = array();

    while ($row =$result->fetch_assoc()) {
        $row['id'] = (int)$row['id'];
        $row['user_id'] = (int)$row['user_id'];
        $row['target_amount'] = (double)$row['target_amount'];
        $row['current_amount'] = (double)$row['current_amount'];
        $array[] =$row;
    }

    echo json_encode(array(
        "result" => "SUCCESS",
        "data" => $array
    ));
} else {
    echo json_encode(array("result" => "ERROR", "message" => "user_id is required"));
}
?>