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

if (isset($_POST['user_id']) && isset($_POST['full_name']) && isset($_POST['username'])) {
    $user_id = (int) $_POST['user_id'];
    $full_name = trim($_POST['full_name']);
    $username = trim($_POST['username']);

    if ($full_name == '' || $username == '') {
        echo json_encode(array('result' => 'ERROR', 'message' => 'Nama lengkap dan username tidak boleh kosong'));
        die();
    }

    if (strpos($username, ' ') !== false) {
        echo json_encode(array('result' => 'ERROR', 'message' => 'Username tidak boleh mengandung spasi'));
        die();
    }
    
    $sql_check = 'SELECT id FROM users WHERE username = ? AND id != ?';
    $stmt_check = $c->prepare($sql_check);
    $stmt_check->bind_param('si', $username, $user_id);
    $stmt_check->execute();
    $res_check = $stmt_check->get_result();

    if ($res_check->num_rows > 0) {
        echo json_encode(array('result' => 'ERROR', 'message' => 'Username sudah digunakan akun lain'));
        die();
    }

    $sql = 'UPDATE users SET full_name = ?, username = ? WHERE id = ?';
    $stmt = $c->prepare($sql);
    $stmt->bind_param('ssi', $full_name, $username, $user_id);

    if ($stmt->execute()) {
        $info = array(
            'result' => 'SUCCESS',
            'message' => 'Profil berhasil diperbarui'
        );
    } else {
        $info = array(
            'result' => 'ERROR',
            'message' => 'Update gagal: ' . $stmt->error
        );
    }
    echo json_encode($info);
} else {
    $info = array('result' => 'ERROR', 'message' => 'user_id, full_name, dan username wajib diisi');
    echo json_encode($info);
}
?>