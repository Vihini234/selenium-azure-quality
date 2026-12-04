package com.vihini.qa.db;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A products row exactly as stored in Azure SQL.
 * Times are LocalDateTime in UTC: the app writes SYSUTCDATETIME(), and reading DATETIME2 as
 * java.sql.Timestamp would wrongly shift it by this machine's time zone.
 */
public record ProductRow(int id, String sku, String name, int quantity, BigDecimal unitPrice,
                         String createdBy, LocalDateTime createdAt,
                         String updatedBy, LocalDateTime updatedAt) {
}
