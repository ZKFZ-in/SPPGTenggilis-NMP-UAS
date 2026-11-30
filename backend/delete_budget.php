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

if (isset($_POST['id']) && isset($_POST['user_id'])) {
    $id = (int) $_POST['id'];
    $user_id = (int) $_POST['user_id'];

    $sql = "DELETE FROM budgets WHERE id = ? AND user_id = ?";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("ii", $id, $user_id);
    $stmt->execute();

    if ($stmt->affected_rows > 0) {
        $info = array("result" => "SUCCESS", "message" => "Anggaran dihapus");
        echo json_encode($info);
    } else {
        $info = array("result" => "ERROR", "message" => "Anggaran tidak ditemukan");
        echo json_encode($info);
    }
} else {
    $info = array("result" => "ERROR", "message" => "Parameter tidak lengkap");
    echo json_encode($info);
}
?>