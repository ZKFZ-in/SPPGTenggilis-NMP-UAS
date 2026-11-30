<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=utf-8");

try {
    $c = new mysqli("localhost", "root", "", "uas_nmp");
} catch (Exception $e) {
    echo json_encode(array("result" => "ERROR", "message" => $e->getMessage()));
    die();
}

if (
    isset($_POST['id']) &&
    isset($_POST['user_id']) &&
    isset($_POST['title']) &&
    isset($_POST['target_amount']) &&
    isset($_POST['current_amount'])
) {

    $id = (int) $_POST['id'];
    $user_id = (int) $_POST['user_id'];
    $title = trim($_POST['title']);
    $target_amount = (double) $_POST['target_amount'];
    $current_amount = (double) $_POST['current_amount'];
    $image_url = isset($_POST['image_url']) ? trim($_POST['image_url']) : "";

    if ($image_url === "") {
        $image_url = "https://images.unsplash.com/photo-1579621970563-ebec7560ff3e?w=400";
    }

    $sql = "UPDATE goals
            SET title = ?, target_amount = ?, current_amount = ?, image_url = ?
            WHERE id = ? AND user_id = ?";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("sddsii", $title, $target_amount, $current_amount, $image_url, $id, $user_id);

    if ($stmt->execute()) {
        echo json_encode(array("result" => "SUCCESS", "message" => "Target tabungan diperbarui"));
    } else {
        echo json_encode(array("result" => "ERROR", "message" => $stmt->error));
    }
} elseif (isset($_POST['id']) && isset($_POST['user_id']) && isset($_POST['add_amount'])) {

    $id = (int) $_POST['id'];
    $user_id = (int) $_POST['user_id'];
    $add_amount = (double) $_POST['add_amount'];

    $sql = "UPDATE goals
            SET current_amount = current_amount + ?
            WHERE id = ? AND user_id = ?";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("dii", $add_amount, $id, $user_id);

    if ($stmt->execute()) {
        echo json_encode(array("result" => "SUCCESS", "message" => "Tabungan berhasil ditambahkan"));
    } else {
        echo json_encode(array("result" => "ERROR", "message" => $stmt->error));
    }
} else {
    echo json_encode(array("result" => "ERROR", "message" => "Parameter tidak lengkap"));
}
?>