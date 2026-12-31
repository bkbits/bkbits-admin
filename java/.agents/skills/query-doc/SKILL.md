---
name: query-doc
description: 从运行中服务的 Swagger / OpenAPI 文档自动查询接口定义。当用户询问某个接口的路径、请求方法、参数、请求体字段、响应结构，或需要列出/搜索服务全部接口、确认接口是否已上线、写 curl/测试脚本前核对接口定义时使用。支持 Swagger 2.0（/swagger-resources + /swagger/v2?group=xxx）与 OpenAPI 3（/v3/api-docs），内置 scripts/swagger_doc.py 直接查询 groups/list/search/show。
---

# query-doc

从运行中服务的 Swagger 文档查询接口定义，避免猜测路径、方法、参数和返回结构。

## 何时使用

- 用户问「XX 接口怎么调 / 有哪些参数 / 返回什么 / 路径是什么」
- 需要列出或搜索某服务的接口清单
- 写 curl、测试脚本前核对接口定义

## 步骤

1. **确定 base URL**（服务地址）：
   - 用户已给出地址 → 直接用（如 `http://127.0.0.1:8088`）
   - 否则读项目配置端口：`app.yml` / `application.yml` 里的 `server.port`（Solon 与 Spring 同名），默认 `http://127.0.0.1:<port>`
   - 仍不确定 → 直接问用户
2. **用脚本查询**（脚本：`.agents/skills/query-doc/scripts/swagger_doc.py`，默认 base `http://127.0.0.1:8088`）：
   ```bash
   python .agents/skills/query-doc/scripts/swagger_doc.py groups --base http://127.0.0.1:8088
   python .agents/skills/query-doc/scripts/swagger_doc.py list   --base http://127.0.0.1:8088
   python .agents/skills/query-doc/scripts/swagger_doc.py search user --base http://127.0.0.1:8088
   python .agents/skills/query-doc/scripts/swagger_doc.py show /api/sys/user/online --base http://127.0.0.1:8088
   python .agents/skills/query-doc/scripts/swagger_doc.py show POST /api/sys/user/kickout --base http://127.0.0.1:8088
   ```
   - 有多个分组时可用 `--group adminApi` 过滤；`show --raw` 输出原始 JSON（排查细节用）
   - Windows 终端中文乱码时加 `PYTHONIOENCODING=utf-8`
   - Git Bash 会把 `/api/xxx` 自动转成 `C:/Program Files/Git/api/xxx`，脚本已自动还原；如遇异常可加 `MSYS_NO_PATHCONV=1`
3. **整理回答**：把结果转成简洁中文文档：方法、路径、权限注解（若 swagger 里没有，需要看源码）、query/path 参数（名称/类型/必填/说明）、请求体字段（含嵌套 schema）、响应字段与状态码。

## 手动查询（脚本不可用时）

- Swagger 2.0 / Solon knife4j：
  - `curl -s http://127.0.0.1:8088/swagger-resources` → 得到分组，`url` 是相对路径（如 `swagger/v2?group=adminApi`），需要拼到 base 上
  - `curl -s "http://127.0.0.1:8088/swagger/v2?group=adminApi"` → Swagger 2.0 JSON（`paths`、`definitions`）
- OpenAPI 3（Spring / 新版服务）：`curl -s http://127.0.0.1:8088/v3/api-docs`（`paths`、`components.schemas`）
- 用 python 解析 JSON 并搜索，比 curl + grep 更可靠：
  ```python
  import urllib.request, json
  d = json.load(urllib.request.urlopen('http://127.0.0.1:8088/swagger/v2?group=adminApi'))
  for p, v in d['paths'].items():
      for m, op in v.items():
          print(m.upper(), p, '|', op.get('summary'))
  ```

## 注意事项

- `swagger-resources` 的 `url` 是相对路径，拼接时 `base + '/' + url.lstrip('/')`
- 服务未启动时脚本会报连接失败 → 提示用户先启动服务，或看源码里的 `@Mapping`/`@ApiOperation`
- Solon 的 swagger 文档里 `basePath` 可能为 null，接口路径就是完整路径
- swagger 只包含接口定义（方法/路径/参数/返回），**不包含** `@SaCheckPermission`、`@Log` 等 Solon 注解；需要权限信息时要再看 Controller 源码
- 返回结构里 `PageResult<T>` 是通用分页包装（`ok`/`code`/`message`/`data`/`total`），可在 `definitions` 里查
