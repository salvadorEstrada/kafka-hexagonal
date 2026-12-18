package com.estrada.payments.infrastructure.adapters.output.persistence;

import java.util.UUID;

public record ClaimedOutboxEvent(
          UUID id,
          String orderId,
          String eventType,
          String payload,
          int attempts)
{
    }
