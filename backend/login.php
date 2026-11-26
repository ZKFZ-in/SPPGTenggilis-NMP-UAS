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

if (isset($_POST['username']) && isset($_POST['password'])) {
    $username = $_POST['username'];
    $password = $_POST['password'];

    $sql = 'SELECT id, username, full_name, current_balance, next_payday_date FROM users WHERE username = ? AND password = ?';
    $stmt = $c->prepare($sql);
    $stmt->bind_param('ss', $username, $password);
    $stmt->execute();
    $result = $stmt->get_result();
    $array = array();

    if ($result->num_rows > 0) {
        while ($row = $result->fetch_assoc()) {
            $array[] = $row;
        }
        echo json_encode(array('result' => 'SUCCESS', 'data' => $array));
    } else {
        echo json_encode(array('result' => 'ERROR', 'message' => 'Invalid username or password'));
        die();
    }
} else {
    $info = array('result' => 'ERROR', 'message' => 'username and password are required');
    echo json_encode($info);
}
?>