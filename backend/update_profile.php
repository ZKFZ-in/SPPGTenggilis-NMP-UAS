<?php
header('Access-Control-Allow-Origin: *');
header('Content-Type: application/json; charset=utf-8');

try {
    $c = new mysqli('localhost', 'root', '', 'uas_nmp');
} catch (Exception $e) {
    $info = array(
        'result' => 'Error',
        'message' => $e->getMessage()
    );
    echo json_encode($info);
    die();
}

if (isset($_POST['user_id']) && isset($_POST['full_name'])) {
    $user_id = (int) $_POST['user_id'];
    $full_name = trim($_POST['full_name']);

    if ($full_name == '') {
        echo json_encode(array('result' => 'ERROR', 'message' => 'Nama lengkap ga boleh kosong'));
        die();
    }

    $sql = 'UPDATE users SET full_name = ? WHERE id = ?';
    $stmt = $c->prepare($sql);
    $stmt->bind_param('si', $full_name, $user_id);

    if ($stmt->execute()) {
        $info = array(
            'result' => 'SUCCESS',
            'message' => 'profile updated'
        );
    } else {
        $info = array(
            'result' => 'ERROR',
            'message' => 'Update gagal: ' . $stmt->error
        );
    }
    echo json_encode($info);
} else {
    $info = array('result' => 'ERROR', 'message' => 'user_id and full_name are required');
    echo json_encode($info);
}
?>