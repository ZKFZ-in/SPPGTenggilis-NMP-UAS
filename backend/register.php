<?php
header('Access-Control-Allow-Origin: *');
header('Content-Type: application/json; charset=utf-8');

try {
    $c = new mysqli('localhost', 'root', '', 'finance_db');
} catch (Exception $e) {
    $info = array(
        'result' => 'Error',
        'message' => $e->getMessage()
    );
    echo json_encode($info);
    die();
}

if (isset($_POST['username']) && isset($_POST['password']) && isset($_POST['full_name'])) {
    $username = $_POST['username'];
    $password = $_POST['password'];
    $full_name = $_POST['full_name'];

    $sql_check = 'SELECT id FROM users WHERE username = ?';
    $stmt_check = $c->prepare($sql_check);
    $stmt_check->bind_param('s', $username);
    $stmt_check->execute();
    $result_check = $stmt_check->get_result();

    if ($result_check->num_rows > 0) {
        $info = array(
            'result' => 'ERROR',
            'message' => 'username already exists'
        );
        echo json_encode($info);
        die();
    }

    $sql = 'INSERT INTO users (username, password, full_name, current_balance) VALUES (?, ?, ?, 0)';
    $stmt = $c->prepare($sql);
    $stmt->bind_param('sss', $username, $password, $full_name);
    $stmt->execute();

    $info = array(
        'result' => 'SUCCESS',
        'message' => 'user registered'
    );
    echo json_encode($info);
} else {
    $info = array('result' => 'ERROR', 'message' => 'all fields are required');
    echo json_encode($info);
}
?>