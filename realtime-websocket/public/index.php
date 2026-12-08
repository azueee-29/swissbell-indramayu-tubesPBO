<?php
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");

if ($_SERVER["REQUEST_METHOD"] === "OPTIONS") {
    http_response_code(200);
    exit;
}

require_once __DIR__ . "/../dao/KamarDao.php";
require_once __DIR__ . "/../service/KamarService.php";

$host = "127.0.0.1";
$port = "3306";
$db   = "db_hotel";
$user = "root";
$pass = "";

try {
    $pdo = new PDO(
        "mysql:host={$host};port={$port};dbname={$db};charset=utf8mb4",
        $user,$pass,
        [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC
        ]
    );

    $service = new KamarService(new KamarDao($pdo));
    $method =$_SERVER["REQUEST_METHOD"];
    $input = json_decode(file_get_contents("php://input"), true) ?? [];

    switch ($method) {
        case "GET":
            $data =$service->getKamars(trim($_GET["search"] ?? ""), trim($_GET["status"] ?? ""));
            echo json_encode(["ok" => true, "data" => $data]);
            break;

        case "POST":
            $id = $service->createKamar($input);
            http_response_code(201);
            echo json_encode(["ok" => true, "id" => $id]);
            break;

        case "PUT":
            $id = (int) ($input["id"] ?? ($_GET["id"] ?? 0));
            $service->updateKamar($id,$input);
            echo json_encode(["ok" => true]);
            break;

        case "DELETE":
            $id = (int) ($_GET["id"] ?? ($input["id"] ?? 0));
            $service->deleteKamar($id);
            echo json_encode(["ok" => true]);
            break;

        default:
            http_response_code(405);
            echo json_encode(["ok" => false, "error" => "Method tidak diizinkan"]);
    }
} catch (InvalidArgumentException $e) {
    http_response_code(400);
    echo json_encode(["ok" => false, "error" => $e->getMessage()]);
} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode(["ok" => false, "error" => $e->getMessage()]);
}