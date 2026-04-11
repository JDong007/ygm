# Implementation Plan: 约个喵猫咪服务平台

**Branch**: `001-cat-care-platform` | **Date**: 2026-04-10 | **Spec**: [link to spec.md]
**Input**: Feature specification from `/specs/001-cat-care-platform/spec.md`

## Summary

Based on the ygm project's Spring Boot microservices architecture and the comprehensive API specification for "约个喵", this implementation plan outlines how to build the cat care service platform. The system will use the existing ygm framework with modules for users, orders, social features, AI integration, and welfare systems, all secured with Sa-Token authentication.

**Scope boundary**: This repository delivers **backend HTTP APIs for client apps only**. Do **not** implement management consoles, `sys_menu`-style back-office flows, or any front-end UI in this codebase.

## Technical Context

**Language/Version**: Java 17 with Spring Boot 3.5.12  
**Primary Dependencies**: 
- MyBatis-Plus for ORM
- Sa-Token for authentication
- Redis for caching
- Easy-ES for Elasticsearch
- Dubbo for service communication
- AWS SDK for OSS file storage
- SnailJob for distributed scheduling
- Hutool utilities

**Storage**: MySQL (primary), Redis (cache), Elasticsearch (search), OSS (files)  
**Testing**: JUnit 5, MockMvc, Docker for integration tests  
**Target Platform**: REST APIs consumed by mobile / mini-program / future SPA (no admin UI or web pages in this repo)  
**Project Type**: Microservices-based REST API platform  
**Performance Goals**: 1000 req/s for APIs, <200ms p95 response time  
**Constraints**: Multi-tenant architecture with tenant isolation, encrypted data transmission  
**Scale/Scope**: Support 10k concurrent users, 100k daily orders, distributed deployment

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- ✅ Library-First: Each module is a standalone service within the microservices architecture
- ✅ CLI Interface: All services expose RESTful APIs (no CLI needed for this web platform)
- ⚠️ Test-First: Integration tests will be implemented but unit tests first priority
- ✅ Integration Testing: Will use real database instances in test containers
- ✅ Observability: SkyWalking tracing, structured logging with Logstash
- ✅ Versioning: API versioning through URL paths (/api/v1/)
- ✅ Simplicity: Uses existing ygm framework components
- ✅ Anti-Abstraction: Direct use of Spring Boot ecosystem
- ✅ Integration-First: Contract tests will validate API interfaces between services

## Project Structure

### Documentation (this feature)

```text
specs/001-cat-care-platform/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── contracts/           # Phase 1 output
└── tasks.md             # Phase 2 output
```

### Source Code (repository root)

```text
# Web application backend structure (Spring Boot microservices)
ygm-modules/
├── ygm-user/            # User management (already exists, extend for cat profile)
│   ├── src/main/java/com/ygm/user/
│   │   ├── controller/YgmUserController.java
│   │   ├── domain/
│   │   │   ├── YgmUser.java
│   │   │   ├── YgmCatProfile.java (NEW)
│   │   │   └── YgmUserAddress.java
│   │   ├── service/
│   │   │   ├── IYgmUserService.java
│   │   │   └── IYgmCatProfileService.java (NEW)
│   │   └── mapper/YgmUserMapper.java
│   └── resources/mapper/YgmUserMapper.xml
├── ygm-mjs/             # New module: Cat sitter management
│   ├── src/main/java/com/ygm/mjs/
│   │   ├── controller/
│   │   │   ├── YgmCleanerProfileController.java
│   │   │   └── YgmCleanerScheduleController.java
│   │   ├── domain/
│   │   │   ├── YgmCleanerProfile.java
│   │   │   ├── YgmCleanerLevel.java
│   │   │   └── YgmServiceNote.java
│   │   ├── service/
│   │   │   ├── IYgmCleanerProfileService.java
│   │   │   └── IYgmCleanerScheduleService.java
│   │   └── mapper/YgmCleanerProfileMapper.xml
├── ygm-order/           # New module: Order management
│   ├── src/main/java/com/ygm/order/
│   │   ├── controller/
│   │   │   ├── YgmOrderController.java
│   │   │   ├── YgmOrderRecordController.java
│   │   │   └── YgmAiReportController.java
│   │   ├── domain/
│   │   │   ├── YgmOrder.java
│   │   │   ├── YgmOrderRecord.java
│   │   │   └── YgmOrderServiceType.java
│   │   ├── service/
│   │   │   ├── IYgmOrderService.java
│   │   │   └── IYgmAiReportService.java
│   │   └── mapper/YgmOrderMapper.xml
├── ygm-social/          # New module: Social features (喵友圈)
│   ├── src/main/java/com/ygm/social/
│   │   ├── controller/
│   │   │   ├── YgmMomentController.java
│   │   │   ├── YgmLikeController.java
│   │   │   └── YgmFollowController.java
│   │   ├── domain/
│   │   │   ├── YgmMoment.java
│   │   │   ├── YgmLike.java
│   │   │   └── YgmFollow.java
│   │   └── service/
├── ygm-ai/              # New module: AI services
│   ├── src/main/java/com/ygm/ai/
│   │   ├── controller/
│   │   │   ├── YgmCatScoreController.java
│   │   │   ├── YgmConsultController.java
│   │   │   └── YgmVoiceAnalysisController.java
│   │   ├── service/
│   │   │   ├── IYgmCatScoreService.java
│   │   │   ├── IYgmAiConsultService.java
│   │   │   └── IYgmVoiceAnalysisService.java
│   │   └── utils/
│   │       ├── YgmCatScoreModel.java
│   │       └── YgmVoiceAnalyzer.java
├── ygm-mall/            # New module: E-commerce
│   ├── src/main/java/com/ygm/mall/
│   │   ├── controller/
│   │   │   ├── YgmMallProductController.java
│   │   │   ├── YgmMallCartController.java
│   │   │   └── YgmMallOrderController.java
│   │   ├── domain/
│   │   │   ├── YgmMallProduct.java
│   │   │   ├── YgmMallCategory.java
│   │   │   └── YgmMallCart.java
│   │   └── service/
├── ygm-welfare/         # New module: Welfare system
│   ├── src/main/java/com/ygm/welfare/
│   │   ├── controller/
│   │   │   ├── YgmFeedingPointController.java
│   │   │   └── YgmTnrDonationController.java
│   │   ├── domain/
│   │   │   ├── YgmFeedingPoint.java
│   │   │   └── YgmTnrDonation.java
│   │   └── service/
└── ygm-adoption/       # New module: Adoption system
    ├── src/main/java/com/ygm/adoption/
    │   ├── controller/
    │   │   ├── YgmAdoptionController.java
    │   │   └── YgmAdoptionApplyController.java
    │   ├── domain/
    │   │   ├── YgmAdoption.java
    │   │   └── YgmAdoptionApply.java
    │   └── service/

ygm-api/
├── ygm-api-user/           # API definitions
├── ygm-api-order/          # New
├── ygm-api-social/         # New
├── ygm-api-ai/             # New
├── ygm-api-mall/           # New
├── ygm-api-welfare/        # New
└── ygm-api-adoption/       # New

config/nacos/
├── ygm-user.yml            # User service config
├── ygm-mjs.yml             # Cat sitter service config
├── ygm-order.yml           # Order service config
├── ygm-social.yml          # Social service config
├── ygm-ai.yml              # AI service config
├── ygm-mall.yml           # Mall service config
├── ygm-welfare.yml         # Welfare service config
└── ygm-adoption.yml        # Adoption service config

tests/
├── unit/                   # Unit tests
└── integration/            # Integration tests with containers
```

**Structure Decision**: The project will use a microservices architecture with separate modules for each domain (user, order, social, AI, etc.), following the existing ygm project structure. Each module will be an independent Spring Boot application with its own database schema and API endpoints.

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| Multiple microservices | Domain separation and independent scaling | Single service would create tight coupling between unrelated domains |
| AI service separation | Specialized ML infrastructure requirements | AI features need different deployment strategy (GPU, model loading) |