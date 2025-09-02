package com.audit.model.entity;

import java.io.Serializable;

public record AuditUser(String id, String email) implements Serializable{}
