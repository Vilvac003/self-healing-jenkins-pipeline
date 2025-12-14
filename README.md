# selfheal-plugin

## Introduction

The **selfheal-plugin** is a Jenkins plugin that introduces *self-healing capabilities* into Jenkins Pipelines. Its purpose is to improve the reliability and resilience of CI/CD processes by automatically detecting failures, classifying errors, and applying recovery strategies without requiring manual intervention.

The plugin is built around proven *resilience patterns*:
- **Retry** – automatically re-executes transiently failing steps
- **Circuit Breaker** – isolates repeatedly failing external services
- **Dead Letter Channel** – safely captures failed steps for later inspection
- **Compensating Transaction** – executes rollback actions to restore a consistent system state

By integrating directly into the Jenkins Pipeline Execution Engine, the selfheal-plugin transforms Jenkins from a reactive tool into a more autonomous, self-regenerating CI/CD platform.

---

## Getting started

1. Build or download the plugin (`.hpi` file).
2. In Jenkins, navigate to **Manage Jenkins → Manage Plugins → Advanced**.
3. Upload the plugin and restart Jenkins.
