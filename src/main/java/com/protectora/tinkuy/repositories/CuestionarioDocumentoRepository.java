package com.protectora.tinkuy.repositories;

import com.protectora.tinkuy.entities.CuestionarioDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CuestionarioDocumentoRepository extends JpaRepository<CuestionarioDocumento, Long> {

}
