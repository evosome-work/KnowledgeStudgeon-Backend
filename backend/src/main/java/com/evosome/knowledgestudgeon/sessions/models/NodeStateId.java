package com.evosome.knowledgestudgeon.sessions.models;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/** Композитный PK node_states: (session_id, node_id). */
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class NodeStateId implements Serializable {

    private UUID sessionId;
    private UUID nodeId;
}
