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

if (isset($_POST['user_id']) && isset($_POST['category']) && isset($_POST['limit_amount'])) {
    $user_id = (int) $_POST['user_id'];
    $category = $_POST['category'];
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
               WHERE user_id = ? AND category != ?";
    $stmtSum = $c->prepare($sqlSum);
    $stmtSum->bind_param("is", $user_id, $category);
    $stmtSum->execute();
    $total_other = (double) $stmtSum->get_result()->fetch_assoc()['total_other'];

    if (($total_other + $limit_amount) > $current_balance) {
        $sisa = $current_balance - $total_other;
        if ($sisa < 0) {
            $sisa = 0;
        }
        $info = array(
            "result" => "ERROR",
            "message" => "Melebihi saldo saat ini! Maksimal anggaran yang bisa diatur: Rp " . number_format($sisa, 0, ',', '.')
        );
        echo json_encode($info);
        die();
    }

    $sql_check = "SELECT id FROM budgets WHERE user_id = ? AND category = ?";
    $stmt_check = $c->prepare($sql_check);
    $stmt_check->bind_param("is", $user_id, $category);
    $stmt_check->execute();
    $result_check = $stmt_check->get_result();

    if ($result_check->num_rows > 0) {
        $sql = "UPDATE budgets SET limit_amount = ? WHERE user_id = ? AND category = ?";
        $stmt = $c->prepare($sql);
        $stmt->bind_param("dis", $limit_amount, $user_id, $category);
        $stmt->execute();
        $info = array("result" => "SUCCESS", "message" => "Anggaran kategori diperbarui");
        echo json_encode($info);
    } else {
        $sql = "INSERT INTO budgets (user_id, category, limit_amount) VALUES (?, ?, ?)";
        $stmt = $c->prepare($sql);
        $stmt->bind_param("isd", $user_id, $category, $limit_amount);
        $stmt->execute();
        $info = array("result" => "SUCCESS", "message" => "Anggaran berhasil ditambahkan");
        echo json_encode($info);
    }
} else {
    $info = array("result" => "ERROR", "message" => "Data anggaran tidak lengkap");
    echo json_encode($info);
}
?>