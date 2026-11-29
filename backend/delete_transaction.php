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

    $sql = "DELETE FROM transactions WHERE id = ? AND user_id = ?";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("ii", $id, $user_id);
    $stmt->execute();

    if ($stmt->affected_rows > 0) {
        $info = array(
            "result" => "SUCCESS",
            "message" => "Transaction deleted successfully"
        );
        echo json_encode($info);
    } else {
        $info = array("result" => "ERROR", "message" => "No transaction found with the given id and user_id.");
        echo json_encode($info);
    }
} else {
    $info = array("result" => "ERROR", "message" => "Transaction Failed to delete. Please check the input parameters.");
    echo json_encode($info);
}
?>