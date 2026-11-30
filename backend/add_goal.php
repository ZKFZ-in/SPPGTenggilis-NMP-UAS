<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=utf-8");

try {
    $c = new mysqli("localhost", "root", "", "uas_nmp");
} catch (Exception $e) {
    echo json_encode(array("result" => "ERROR", "message" => $e->getMessage()));
    die();
}

if (isset($_POST['user_id']) && isset($_POST['title']) && isset($_POST['target_amount'])) {$user_id = (int) $_POST['user_id'];$title = trim($_POST['title']);$target_amount = (double) $_POST['target_amount'];$current_amount = isset($_POST['current_amount']) ? (double)$_POST['current_amount'] : 0.0;
    $image_url = isset($_POST['image_url']) ? trim($_POST['image_url']) : "";

    if ($image_url === "") {
        $image_url = "https://images.unsplash.com/photo-1579621970563-ebec7560ff3e?w=400";
    }

    $sql = "INSERT INTO goals (user_id, title, target_amount, current_amount, image_url)
            VALUES (?, ?, ?, ?, ?)";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("isdds", $user_id, $title,$target_amount, $current_amount,$image_url);

    if ($stmt->execute()) {
        echo json_encode(array("result" => "SUCCESS", "message" => "Target tabungan ditambahkan"));
    } else {
        echo json_encode(array("result" => "ERROR", "message" => $stmt->error));
    }
} else {
    echo json_encode(array("result" => "ERROR", "message" => "Data target tidak lengkap"));
}
?>