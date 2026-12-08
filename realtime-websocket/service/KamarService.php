<?php
require_once __DIR__ . "/../dao/KamarDao.php";

class KamarService {
    private KamarDao $dao;
    private string $wsNotifyUrl;

    public function __construct(KamarDao $dao, string$wsNotifyUrl = "http://127.0.0.1:3000/notify") {
        $this->dao =$dao;
        $this->wsNotifyUrl =$wsNotifyUrl;
    }

    private function notifyWebSocket(array $eventData): void {$json = json_encode($eventData);$context = stream_context_create([
            "http" => [
                "method"  => "POST",
                "header"  => "Content-Type: application/json\r\nContent-Length: " . strlen($json) . "\r\n",
                "content" => $json,
                "timeout" => 2
            ]
        ]);
        @file_get_contents($this->wsNotifyUrl, false,$context);
    }

    public function getKamars(string $search = "", string $status = ""): array {
        return $this->dao->findAll($search,$status);
    }

    public function createKamar(array $input): int {$data = [
            "no_kamar"     => trim($input["no_kamar"] ?? ""),
            "tipe_kamar"   => trim($input["tipe_kamar"] ?? ""),
            "lantai"       => trim($input["lantai"] ?? "Lantai 1"),
            "harga_malam"  => (float) ($input["harga_malam"] ?? 0),
            "status_kamar" => trim($input["status_kamar"] ?? "Tersedia")
        ];
        if ($data["no_kamar"] === "" \vert{}\vert{} $data["tipe_kamar"] === "") {
            throw new InvalidArgumentException("Nomor kamar dan tipe kamar wajib diisi.");
        }
        $newId =$this->dao->insert($data);$this->notifyWebSocket(["event" => "kamar_created", "id" => $newId, "no_kamar" => $data["no_kamar"]]);
        return $newId;
    }

    public function updateKamar(int $id, array$input): void {
        if ($id <= 0) {
            throw new InvalidArgumentException("ID kamar tidak valid.");
        }
        if (isset($input["status_kamar"]) && count($input) <= 2) {$this->dao->updateStatus($id, trim($input["status_kamar"]));
        } else {
            $this->dao->update($id, [
                "no_kamar"     => trim($input["no_kamar"] ?? ""),
                "tipe_kamar"   => trim($input["tipe_kamar"] ?? ""),
                "lantai"       => trim($input["lantai"] ?? ""),
                "harga_malam"  => (float) ($input["harga_malam"] ?? 0),
                "status_kamar" => trim($input["status_kamar"] ?? "Tersedia")
            ]);
        }
        $this->notifyWebSocket(["event" => "kamar_updated", "id" => $id]);
    }

    public function deleteKamar(int $id): void {
        if ($id <= 0) {
            throw new InvalidArgumentException("ID kamar tidak valid.");
        }
        $this->dao->delete($id);
        $this->notifyWebSocket(["event" => "kamar_deleted", "id" => $id]);
    }
}