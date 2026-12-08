<?php
class KamarDao {
    private PDO $pdo;

    public function __construct(PDO $pdo) {
        $this->pdo =$pdo;
    }

    public function findAll(string $search = "", string $status = ""): array {
        $sql = "SELECT id, no_kamar, tipe_kamar, lantai, harga_malam, status_kamar FROM kamars WHERE 1=1";
        $params = [];

        if ($search !== "") {
            $sql .= " AND (no_kamar LIKE :q OR tipe_kamar LIKE :q OR lantai LIKE :q)";
            $params[":q"] = "\%{$search}%";
        }
        if ($status !== "" && $status !== "Semua Status") {
            $sql .= " AND status_kamar = :status";
            $params[":status"] = $status;
        }
        $sql .= " ORDER BY id ASC";

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);
        return $stmt->fetchAll();
    }

    public function insert(array $data): int {
        $stmt =$this->pdo->prepare(
            "INSERT INTO kamars (no_kamar, tipe_kamar, lantai, harga_malam, status_kamar)
             VALUES (:no_kamar, :tipe_kamar, :lantai, :harga_malam, :status_kamar)"
        );
        $stmt->execute([
            ":no_kamar"     => $data["no_kamar"],
            ":tipe_kamar"   => $data["tipe_kamar"],
            ":lantai"       => $data["lantai"],
            ":harga_malam"  => $data["harga_malam"],
            ":status_kamar" => $data["status_kamar"]
        ]);
        return (int) $this->pdo->lastInsertId();
    }

    public function updateStatus(int $id, string$statusKamar): bool {
        $stmt =$this->pdo->prepare("UPDATE kamars SET status_kamar = :status WHERE id = :id");
        return $stmt->execute([":status" => $statusKamar, ":id" => $id]);
    }

    public function update(int $id, array$data): bool {
        $stmt =$this->pdo->prepare(
            "UPDATE kamars
             SET no_kamar = :no_kamar, tipe_kamar = :tipe_kamar, lantai = :lantai,
                 harga_malam = :harga_malam, status_kamar = :status_kamar
             WHERE id = :id"
        );
        return $stmt->execute([
            ":no_kamar"     => $data["no_kamar"],
            ":tipe_kamar"   => $data["tipe_kamar"],
            ":lantai"       => $data["lantai"],
            ":harga_malam"  => $data["harga_malam"],
            ":status_kamar" => $data["status_kamar"],
            ":id"           => $id
        ]);
    }

    public function delete(int $id): bool {
        $stmt =$this->pdo->prepare("DELETE FROM kamars WHERE id = :id");
        return $stmt->execute([":id" => $id]);
    }
}