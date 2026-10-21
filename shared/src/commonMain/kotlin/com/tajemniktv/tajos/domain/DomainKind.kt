/*
 * Copyright (c) Grzegorz Kaczmarski (TajemnikTV) 2026. All rights reserved.
 */

package com.tajemniktv.tajos.domain

import kotlinx.serialization.Serializable

/**
 * Built-in, first-class LifeOS domains.
 *
 * Domains are product-level lenses over shared system data and are not equivalent
 * to user-defined Areas. Explicit ItemDomainEntity assignments control membership in
 * every assigned domain. For unclassified items, DomainLensQueries infers Finance/Health
 * membership from existing signals so capture does not require manual classification.
 */
@Serializable
enum class DomainKind {
    /**
     * Domain relating to financial responsibilities, tracking expenses, budgeting, and bills.
     */
    FINANCES,

    /**
     * Domain relating to medical responsibilities, health tracking, appointments, and general wellbeing.
     */
    HEALTH,

    /**
     * Domain relating to learning, studies, classes, assignments, and educational resources.
     */
    EDUCATION,

    /**
     * Domain relating to tracking social connections, context around individuals, and maintaining relationships.
     */
    RELATIONSHIPS,
}
