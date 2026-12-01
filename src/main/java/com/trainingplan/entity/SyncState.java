package com.trainingplan.entity;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sync_state")
public class SyncState {
  @Id private String entityType;

  @Column private Instant lastSuccessfulSyncAt;

  @Column private Instant lastAttemptAt;

  @Column(columnDefinition = "text")
  private String lastError;
}
