API 规范（摘要）— 智赛通平台

总体约定
- 所有 API 使用 HTTPS
- 统一响应体：{ "code":0, "message":"OK", "data": ... }
- 认证：Authorization: Bearer <access_token>
- 分页：page,size（或 cursor）
- 错误码：400xx 业务错误，401xx 认证错误，500xx 系统错误

重要接口一览
1) CAS 回调
- POST /api/auth/cas/callback?ticket=ST-xxx
- 返回 access_token, expires_in, user

2) 登录与刷新
- POST /api/auth/refresh (使用 HttpOnly Refresh cookie)
- POST /api/auth/logout (撤销 tokens)

3) 赛事
- GET /api/competitions?page=1&size=20&tag=AI
- GET /api/competitions/{id}
- POST /api/competitions (requires permission)
- PUT /api/competitions/{id}
- DELETE /api/competitions/{id}

请求示例：POST /api/competitions
{
  "title":"全国大学生算法竞赛",
  "summary":"...",
  "tags":["算法","AI"],
  "registration_start":"2026-03-01T00:00:00",
  "registration_end":"2026-03-15T23:59:59",
  "event_start":"2026-04-01T09:00:00",
  "event_end":"2026-04-03T18:00:00",
  "settings":{"max_team_size":5}
}

4) 分片上传（流程）
- POST /api/assets/precheck {checksum,size,project_id}
- POST /api/assets/initiate -> 返回 uploadId, partSize, presigned parts
- 上传 parts 至 presigned URLs
- POST /api/assets/complete {uploadId, parts:[{partNumber,etag},...]} -> 后端合并并写版本

5) AI 推荐
- POST /api/ai/match/sync {project_id, top_k, filters}
- POST /api/ai/match/async -> 返回 task_id
- GET  /api/ai/match/task/{task_id}

6) 邀请
- POST /api/projects/{project_id}/invite {invitee_id}
- GET /api/projects/{project_id}/invitations

示例错误响应
{
  "code":40002,
  "message":"权限不足",
  "data":null
}

限流与幂等
- 对敏感操作（登录刷新、邀请、文件合并）使用幂等 key 或 DB 唯一索引
- 对高频接口（登录、refresh、ai/match）使用 Redis 限流（token bucket）

Swagger/OpenAPI
- 后端使用 springdoc-openapi 自动生成 Swagger UI：/swagger-ui.html 或 /v3/api-docs
