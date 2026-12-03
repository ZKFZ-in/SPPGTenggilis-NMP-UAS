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

if (isset($_POST['user_id']) && isset($_POST['password'])) {
    $user_id = (int) $_POST['user_id'];
    $password = ($_POST['password']);

    if ($password == '') {
        echo json_encode(array('result' => 'ERROR', 'message' => 'Password baru tidak boleh kosong'));
        die();
    }

    $sql = 'UPDATE users SET password = ? WHERE id = ?';
    $stmt = $c->prepare($sql);
    $stmt->bind_param('si', $password, $user_id);

    if ($stmt->execute()) {
        $info = array(
            'result' => 'SUCCESS',
            'message' => 'Password berhasil diperbarui'
        );
    } else {
        $info = array(
            'result' => 'ERROR',
            'message' => 'Gagal mengubah password: ' . $stmt->error
        );
    }
    echo json_encode($info);
} else {
    $info = array('result' => 'ERROR', 'message' => 'user_id dan password wajib diisi');
    echo json_encode($info);
}
?>