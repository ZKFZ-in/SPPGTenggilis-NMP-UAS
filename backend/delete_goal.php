<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=utf-8");

try {
    $c = new mysqli("localhost", "root", "", "uas_nmp");
} catch (Exception $e) {
    echo json_encode(array("result" => "ERROR", "message" => $e->getMessage()));
    die();
}

if (isset($_POST['id']) && isset($_POST['user_id'])) {
    $id = (int) $_POST['id'];
    $user_id = (int) $_POST['user_id'];

    $sql = "DELETE FROM goals WHERE id = ? AND user_id = ?";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("ii", $id, $user_id);
    $stmt->execute();

    if ($stmt->affected_rows > 0) {
        echo json_encode(array("result" => "SUCCESS", "message" => "Target tabungan dihapus"));
    } else {
        echo json_encode(array("result" => "ERROR", "message" => "Target tidak ditemukan"));
    }
} else {
    echo json_encode(array("result" => "ERROR", "message" => "Parameter tidak lengkap"));
}
?>