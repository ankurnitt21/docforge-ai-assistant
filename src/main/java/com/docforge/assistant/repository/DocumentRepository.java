package com.docforge.assistant.repository;

import com.docforge.assistant.entity.DocumentEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<DocumentEntity, UUID> {

    Optional<DocumentEntity> findByChecksum(String checksum);
}
