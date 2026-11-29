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

if (isset($_POST['id']) && isset($_POST['user_id'])) {
    $id = (int) $_POST['id'];
    $user_id = (int) $_POST['user_id'];

    $sql_old = 'SELECT type, amount FROM transactions WHERE id = ? AND user_id = ?';
    $stmt_old = $c->prepare($sql_old);
    $stmt_old->bind_param('ii', $id, $user_id);
    $stmt_old->execute();
    $res_old = $stmt_old->get_result();

    if ($res_old->num_rows == 0) {
        echo json_encode(array('result' => 'ERROR', 'message' => 'No transaction found with the given id and user_id.'));
        die();
    }

    $old = $res_old->fetch_assoc();
    $old_type = $old['type'];
    $old_amount = (float) $old['amount'];

    $sql = 'DELETE FROM transactions WHERE id = ? AND user_id = ?';
    $stmt = $c->prepare($sql);
    $stmt->bind_param('ii', $id, $user_id);
    $stmt->execute();

    if ($stmt->affected_rows > 0) {
        if (strtolower($old_type) == 'income') {
            $sql_bal = 'UPDATE users SET current_balance = current_balance - ? WHERE id = ?';
        } else {
            $sql_bal = 'UPDATE users SET current_balance = current_balance + ? WHERE id = ?';
        }
        $stmt_bal = $c->prepare($sql_bal);
        $stmt_bal->bind_param('di', $old_amount, $user_id);
        $stmt_bal->execute();

        $info = array(
            'result' => 'SUCCESS',
            'message' => 'Transaction deleted successfully'
        );
        echo json_encode($info);
    } else {
        $info = array('result' => 'ERROR', 'message' => 'No transaction found with the given id and user_id.');
        echo json_encode($info);
    }
} else {
    $info = array('result' => 'ERROR', 'message' => 'Transaction Failed to delete. Please check the input parameters.');
    echo json_encode($info);
}
?>