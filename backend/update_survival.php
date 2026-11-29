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

if (isset($_POST['user_id']) && isset($_POST['current_balance']) && isset($_POST['next_payday_date'])) {
    $user_id = (int) $_POST['user_id'];
    $current_balance = (float) $_POST['current_balance'];
    $next_payday_date = $_POST['next_payday_date'];

    $sql = 'UPDATE users SET current_balance = ?, next_payday_date = ? WHERE id = ?';
    $stmt = $c->prepare($sql);
    if (!$stmt) {
        echo json_encode(array('result' => 'ERROR', 'message' => 'Prepare gagal: ' . $c->error));
        die();
    }

    $stmt->bind_param('dsi', $current_balance, $next_payday_date, $user_id);

    if ($stmt->execute()) {
        $info = array(
            'result' => 'SUCCESS',
            'message' => 'survival updated',
            'affected_rows' => $stmt->affected_rows,
            'received' => $_POST
        );
    } else {
        $info = array(
            'result' => 'ERROR',
            'message' => 'Execute gagal: ' . $stmt->error
        );
    }
    echo json_encode($info);
}
?>