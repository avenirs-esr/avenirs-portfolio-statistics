# 📦 Changelog

This file tracks all notable changes to this repository, following
the [Keep a Changelog](https://keepachangelog.com/en/1.0.0/) format
and [Conventional Commits](https://www.conventionalcommits.org/) standard.

---

## [Unreleased]

- **Initialization of the statistics micro-service**
    - Collection of the COFOLIO usage events: `POST /statistics/events`, restricted to the internal
      services (`X-API-Key` and `statistic-event:record`, no admin token), idempotent when the
      emitter provides an `eventId`.
    - The actor of an event is a pseudonymized `actorId` (HMAC-SHA256 of its eppn); the institution
      and the program are optional `metadata` keys.
    - Count of the collected events by type, institution (`institutionId` metadata key) and period:
      `GET /statistics/events/count`, restricted to `ROLE_SUPER_ADMIN`.
- **Update process**
    - New database `avenirs_statistics` (schema `dev`), created by srv-dev (`services/avenirs-portfolio/db-init`).
    - The changelog creates the `statistic_event` table and its two indexes
      (`event_type, occurred_at`) and (`actor_id, occurred_at`).
