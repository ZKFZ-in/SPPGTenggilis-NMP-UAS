<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=utf-8");

try {
    $c = new mysqli("localhost", "root", "", "uas_nmp");
} catch (Exception $e) {
    $info = array(
        "result" => "ERROR",
        "message" => $e->getMessage()
    );
    echo json_encode($info);
    die();
}

if (isset($_POST['id']) && isset($_POST['user_id']) && isset($_POST['limit_amount'])) {
    $id = (int) $_POST['id'];
    $user_id = (int) $_POST['user_id'];
    $limit_amount = (double) $_POST['limit_amount'];

    $sqlUser = "SELECT current_balance FROM users WHERE id = ?";
    $stmtUser = $c->prepare($sqlUser);
    $stmtUser->bind_param("i", $user_id);
    $stmtUser->execute();
    $resUser = $stmtUser->get_result();

    if ($resUser->num_rows == 0) {
        $info = array("result" => "ERROR", "message" => "User tidak ditemukan");
        echo json_encode($info);
        die();
    }
    $current_balance = (double) $resUser->fetch_assoc()['current_balance'];

    $sqlSum = "SELECT COALESCE(SUM(limit_amount), 0) AS total_other
               FROM budgets
               WHERE user_id = ? AND id != ?";
    $stmtSum = $c->prepare($sqlSum);
    $stmtSum->bind_param("ii", $user_id, $id);
    $stmtSum->execute();
    $total_other = (double) $stmtSum->get_result()->fetch_assoc()['total_other'];

    if (($total_other + $limit_amount) > $current_balance) {
        $sisa = $current_balance - $total_other;
        if ($sisa < 0) {
            $sisa = 0;
        }
        $info = array(
            "result" => "ERROR",
            "message" => "Melebihi saldo saat ini! Maksimal anggaran untuk kategori ini: Rp " . number_format($sisa, 0, ',', '.')
        );
        echo json_encode($info);
        die();
    }

    $sql = "UPDATE budgets SET limit_amount = ? WHERE id = ? AND user_id = ?";
    $stmt = $c->prepare($sql);
    $stmt->bind_param("dii", $limit_amount, $id, $user_id);
    $stmt->execute();

    $info = array("result" => "SUCCESS", "message" => "Batas anggaran diperbarui");
    echo json_encode($info);
} else {
    $info = array("result" => "ERROR", "message" => "Parameter tidak lengkap");
    echo json_encode($info);
}
?>