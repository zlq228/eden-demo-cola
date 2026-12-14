# 需求 E1：角色聚合（Role）生产级主链路复原与业务规则加固 — PRD 需求说明书

> **需求编号**：`E1`  
> **所属项目**：`eden-demo-cola`（企业级 COLA 5 模块 RBAC 权限系统）  
> **实战模式**：Git 双分支精准挖空补全 + 大厂 IAM/RBAC 生产级业务规则加固  
> **所在分支**：`practice-lab`（可基于此拉出 `feat/e1-role-core` 开发；**实战期间禁止切到 `origin-solution` 偷看**）  
> **下发角色**：Tech Lead / 架构评审官  
> **版本状态**：v1.0（已结合大厂生产级标准定稿，支持开发过程中按交互反馈迭代补充）

---

## 一、业务背景与目标

你是新入职权限中台（IAM / RBAC）团队的后端研发。当前 `eden-demo-cola` 仓库已具备完好的 **`user`（用户）**、**`permission`（权限）**、**`menu`（菜单）** 三个聚合及跨聚合服务 **`rbac`（`RbacDomainService`）**，数据库表结构与 MyBatis Mapper 已就绪。

现在需要你从零独立设计并完整落地 **角色聚合（`role`）跨 COLA 五层（`client` / `domain` / `infrastructure` / `app` / `adapter`）的全部核心读写链路**。  
与传统“简单 CRUD”不同，权限中台的角色管理属于**高危核心资产写操作**（误删/误禁用管理员角色可导致全系统锁死，脏权限关联会导致越权或鉴权失效），因此必须按**大厂生产级 IAM 稳定性与安全红线**进行充血领域建模与全链路实现。

### 本需求核心训练目标
1. **读存量顺链路**：通过阅读同仓完好的 `user` / `menu` / `permission` / `rbac` 源码，摸清工程约定（COLA DTO、MapStruct、MyBatis-Plus、`ClientAssert`/`ServerAssert` 异常体系、事务边界、Spock 单测风格）；
2. **充血领域建模（拒绝贫血 CRUD）**：落地双不可变值对象（`RoleCode`、`RoleName`）、Fail-Fast 状态机（`RoleStatus`）、系统内置角色保护不变量、禁用态写保护、角色安全删除前置守卫与角色克隆规则；
3. **CQRS 读写双路清晰分离**：写操作与跨聚合领域查询走 `domain` 聚合与 `Gateway`，单条详情与条件分页列表走 `QryExe → Mapper + Assembler` 读直通并带分页上限防 OOM 护栏；
4. **工程规范与异常分级**：建立独立 `RoleErrorCode` 契约常量，严格区分业务拦截（`ClientException` / `ClientAssert`）与系统/数据故障（`ServerException` / `ServerAssert`），杜绝魔法字符串与裸抛 `IllegalArgumentException`。

---

## 二、存量环境与约束边界（入职必读）

### 2.1 已就绪的数据表与底层 Mapper（禁止改表结构）
详见 [changes.sql](../../../eden-demo-cola-infrastructure/src/main/resources/db/changelog/1.0.0/changes.sql)：
- 主表 `demo_role`：`id`（自增主键）、`code`（`VARCHAR(30)`, `UNIQUE`）、`name`（`VARCHAR(50)`）、`description`（`VARCHAR(200)`）、`status`（`TINYINT`, `0=禁用, 1=启用`）、`sort`（`INT`, 默认 `0`）、`created_at`、`updated_at`。
- 角色-权限关联表 `demo_role_permission`：`(role_id, permission_id)` **联合主键**。
- 角色-菜单关联表 `demo_role_menu`：`(role_id, menu_id)` **联合主键**。
- 用户-角色关联表 `demo_user_role`：`(user_id, role_id)` **联合主键**。

存量已保留可直接使用的基础设施与跨聚合资产：
- `RoleDO`、`RoleMapper`（含 `selectByCode`、`countByCode`、`selectByIds`、`selectAllEnabled`、`countUserByRoleId` 及 MyBatis-Plus `BaseMapper`）、`RolePermissionMapper`、`RoleMenuMapper`；
- `RoleDTO`（被 `user` 域复用，请保持向后兼容，勿破坏其既有字段）；
- `PermissionGateway`（含 `findByIds`）、`MenuGateway`（含 `findByIds`、`Menu#isVisible()`）、`RbacDomainService`（含 `isRoleInUse`）；
- `PermissionAssembler`、`MenuAssembler`（含树形构建能力，可供查询角色权限/菜单树时复用）。

### 2.2 挖空骨架与跨聚合兼容约束
为保证周边 `user / menu / permission / rbac` 模块在挖空期持续可编译，以下 6 个文件保留了跨聚合依赖的最小签名骨架（内部实现已清空并抛 `UnsupportedOperationException("TODO(E1)")`），你需要将其完整实现并扩展为生产级设计：
- [Role.java](../../../eden-demo-cola-domain/src/main/java/org/ylzl/eden/demo/domain/role/entity/Role.java)
- [RoleStatus.java](../../../eden-demo-cola-domain/src/main/java/org/ylzl/eden/demo/domain/role/entity/RoleStatus.java)
- [RoleCode.java](../../../eden-demo-cola-domain/src/main/java/org/ylzl/eden/demo/domain/role/valueobject/RoleCode.java)
- [RoleName.java](../../../eden-demo-cola-domain/src/main/java/org/ylzl/eden/demo/domain/role/valueobject/RoleName.java)
- [RoleGateway.java](../../../eden-demo-cola-domain/src/main/java/org/ylzl/eden/demo/domain/role/gateway/RoleGateway.java)
- [RoleConvertor.java](../../../eden-demo-cola-infrastructure/src/main/java/org/ylzl/eden/demo/infrastructure/role/database/convertor/RoleConvertor.java)

> **兼容红线**：`Role.reconstitute(...)`、`Role.isEnabled()`、`RoleCode.of(String)`、`RoleName.of(String)`、`RoleGateway` 已保留的 4 个方法签名以及 `RoleConvertor.toEntity(RoleDO)` 被跨聚合模块与单测调用，补全实现时须保持签名兼容（`RbacDomainServiceTest` 须随 `domain` 完成一并转绿）。

---

## 三、功能需求与 API 契约（共 12 个能力）

Web REST 统一前缀沿用 `API.WEB_API_PATH + "/roles"`（即 `/api/roles`）。`RoleService`（位于 `client` 层）暴露同名或语义对等的 12 个应用服务接口，返回 COLA 标准响应（`Response` / `SingleResponse<T>` / `MultiResponse<T>` / `PageResponse<T>`）。

### 3.1 写操作清单（8 个）

| 序号 | 能力 | HTTP 映射 | 核心入参 | 返回值 | 业务摘要 |
| :---: | :--- | :--- | :--- | :--- | :--- |
| W1 | 创建角色 | `POST /api/roles` | `code`, `name`, `description`(选), `sort`(选) | `Response` | 创建普通自定义角色，默认启用态 |
| W2 | 修改角色 | `PUT /api/roles/{id}` | `id`, `name`(选), `description`(选), `sort`(选) | `Response` | 修改基础信息，**编码不可变更** |
| W3 | 启用角色 | `PUT /api/roles/{id}/enable` | `id` | `Response` | 仅禁用态可启用，重复启用严拦截 |
| W4 | 禁用角色 | `PUT /api/roles/{id}/disable` | `id` | `Response` | 仅启用态可禁用，系统内置角色禁止禁用 |
| W5 | 删除角色 | `DELETE /api/roles/{id}` | `id` | `Response` | 须同时过“非系统内置 + 已禁用 + 无用户绑定”三关，并原子清理关联表 |
| W6 | 分配权限 | `PUT /api/roles/{id}/permissions` | `roleId`, `permissionIds` | `Response` | 覆盖式全量重置角色权限（去重 + 存在性校验 + 数量上限 + 状态/内置保护） |
| W7 | 分配菜单 | `PUT /api/roles/{id}/menus` | `roleId`, `menuIds` | `Response` | 覆盖式全量重置角色菜单（去重 + 存在性及可见性校验 + 数量上限 + 状态保护） |
| W8 | **克隆角色（进阶业务）** | `POST /api/roles/{id}/clone` | `sourceRoleId`, `targetCode`, `targetName`, `description`(选), `sort`(选) | `SingleResponse<RoleDTO>` | 基于源角色原子克隆出新角色（含权限与菜单），新角色默认禁用态 |

### 3.2 读操作清单（4 个）

| 序号 | 能力 | HTTP 映射 | 核心入参 | 返回值 | 链路要求 |
| :---: | :--- | :--- | :--- | :--- | :--- |
| R1 | 按 ID 查详情 | `GET /api/roles/{id}` | `id` | `SingleResponse<RoleDTO>` | **CQRS 读直通**（`QryExe → RoleMapper + RoleAssembler`），不存在抛业务异常 |
| R2 | 条件分页列表 | `GET /api/roles` | `code`(模糊,选), `name`(模糊,选), `status`(选), `pageIndex`, `pageSize` | `PageResponse<RoleDTO>` | **CQRS 读直通**，按 `sort` 升序；强制 `pageSize` 上限护栏（见 4.7） |
| R3 | 查角色权限列表 | `GET /api/roles/{id}/permissions` | `roleId` | `MultiResponse<PermissionDTO>` | 校验角色存在 → 查关联权限 ID → 组装 `PermissionDTO` 列表（空关联直接返回空集合，不发无意义 `IN ()` SQL） |
| R4 | 查角色菜单树 | `GET /api/roles/{id}/menus` | `roleId` | `MultiResponse<MenuTreeDTO>` | 校验角色存在 → 查关联菜单 ID → 过滤可见菜单并构建菜单树返回（空关联直接返回空集合） |

---

## 四、核心业务规则与不变量红线（大厂生产级标准）

以下所有核心业务规则**必须内聚在 `domain` 层**（值对象 / 聚合根 / 领域服务），严禁退化为把 `if-else` 堆在 `Controller` 或 `CmdExe` 中的贫血脚本。

### 4.1 值对象不可变与自校验规则
1. **`RoleCode`（角色编码）**：
   - 非空校验（空白字符串拦截）；
   - 自动标准化：`trim()` 并转全大写（`toUpperCase()`）；
   - 格式校验：必须满足正则 `^[A-Z][A-Z0-9_]{1,29}$`（大写字母开头，仅含大写字母、数字、下划线，长度 2~30 位）；
   - **系统保留编码判定能力**：提供语义化方法（如 `isSystemReserved()`），判定规则为：**等于 `"SUPER_ADMIN"` 或以 `"SYS_"` 开头**。
2. **`RoleName`（角色名称）**：
   - 非空校验（空白字符串拦截）；
   - 自动 `trim()`；
   - 长度校验：必须在 `2 ~ 50` 个字符之间。
3. **`sort`（排序号）与 `description`（描述）**：
   - `sort` 为 `null` 时创建默认 `0`；若显式传入，不允许为负数（`sort < 0` 抛业务异常）；
   - `description` 超过 200 字符抛业务异常（与 `demo_role.description VARCHAR(200)` 对齐，防止数据库截断/SQL 报错）。

### 4.2 系统内置保护角色红线（IAM 核心防自锁机制）
凡满足 `RoleCode.isSystemReserved()`（即 `SUPER_ADMIN` 或 `SYS_*` 前缀）的角色，视为系统初始化生成的受保护内置角色：
1. **禁止人工新建或克隆生成**：通过 `createRole` 或 `cloneRole` 传入系统保留编码（如 `SUPER_ADMIN`、`SYS_TEST`）时，直接抛业务异常拦截（防止普通管理员绕过权限体系造出删不掉的“僵尸内置角色”）；
2. **禁止禁用**：调用 `disableRole` 禁用系统内置角色时，领域层直接抛业务异常拦截；
3. **禁止删除**：调用 `removeRole` 删除系统内置角色时，领域层直接抛业务异常拦截；
4. **禁止清空全部权限**：调用 `assignPermissions` 对系统内置角色传入空列表（或 `null`）时，领域层直接抛业务异常拦截（允许调整/增删部分权限，但不允许清空为零）；
5. **禁止被克隆**：调用 `cloneRole` 以系统内置角色作为源角色进行克隆时，领域层直接抛业务异常拦截（防超管权限通过克隆旁路扩散）；
6. **允许修改展示信息**：允许通过 `modifyRole` 调整内置角色的 `name` / `description` / `sort`（编码不可变）。

### 4.3 角色状态机与 Fail-Fast 解析红线
1. **合法状态集合**：`DISABLED(0, "禁用")`、`ENABLED(1, "启用")`。
2. **Fail-Fast 反序列化**：`RoleStatus.of(Integer code)` 遇到 `null` 或未知状态码（如数据库脏数据 `99`）时，**严禁静默降级返回 `DISABLED`**，必须立即抛出系统/数据异常（`ServerException` / `ServerAssert`）阻断脏数据进入内存并触发告警。
3. **状态流转守卫（严格显式拦截，不静默吞错）**：
   - `enable()`：仅 `DISABLED → ENABLED` 合法；若当前已是 `ENABLED`，抛业务异常（`ClientException`）；
   - `disable()`：仅 `ENABLED → DISABLED` 合法且非系统内置角色；若当前已是 `DISABLED`，抛业务异常；若为系统内置角色，抛业务异常。
4. **禁用态写保护**：
   - 已禁用（`DISABLED`）的角色**禁止分配权限（`assignPermissions`）与分配菜单（`assignMenus`）**，必须先启用角色后才能重新授权（该校验须内聚在 `Role` 聚合根行为中）。

### 4.4 角色安全删除三道防线
删除角色（`removeRole`）必须按顺序全部满足以下 3 个前置条件，任一不满足即抛业务异常：
1. **存在性 & 非系统内置**：目标角色必须存在，且不能是系统内置保护角色；
2. **先停用再删除（防误删线上生效角色）**：目标角色当前必须已处于 **`DISABLED`（禁用）状态**，处于 `ENABLED` 状态的角色严禁直接删除；
3. **无用户占用（跨聚合校验）**：必须通过跨聚合领域服务 `RbacDomainService.isRoleInUse(roleId)` 校验该角色未被任何用户绑定；若存在绑定用户，严禁删除。
4. **原子级联清理**：校验通过后，在同一事务内依次清理 `demo_role_permission`、`demo_role_menu` 与 `demo_role` 记录。

### 4.5 权限分配 & 菜单分配防脏写与稳定性规则
1. **前置校验**：目标角色必须存在，且处于可授权状态（`ENABLED`）；若为系统内置角色分配权限，列表不能为空。
2. **空集合语义**：`permissionIds` / `menuIds` 为 `null` 或空列表时（非系统内置角色清空权限场景），表示**清空**该角色已有的全部权限/菜单关联。
3. **自动去重 & 过滤非法空元素**：
   - 列表中若含 `null` 元素，抛业务异常拦截；
   - 对重复 ID 自动保序去重（防止写入联合主键表 `demo_role_permission` / `demo_role_menu` 触发 SQL 唯一键冲突）。
4. **单角色分配数量上限护栏**：
   - 去重后权限数量上限 **200 条**，菜单数量上限 **200 条**；超出上限直接抛业务异常拦截（防止超大集合拖垮 `batchInsert` SQL 与鉴权查询性能）。
5. **批量存在性校验（Fail-Fast 防悬空脏关联）**：
   - **分配权限**：批量调用 `PermissionGateway.findByIds(distinctIds)`，若查出的权限数量与请求去重数量不一致，找出缺失的 ID 并抛出业务异常，**绝不允许把不存在的 `permissionId` 写入关联表**；
   - **分配菜单**：批量调用 `MenuGateway.findByIds(distinctIds)`，若存在缺失菜单 ID 立即抛业务异常；同时若目标菜单中存在 **不可见/隐藏状态（`!menu.isVisible()`）** 的菜单，直接抛业务异常拦截（禁用/隐藏菜单不可授权给角色）。

### 4.6 角色克隆（`cloneRole`）业务规则
用于运营/权限管理员基于现有角色模板快速创建相似岗位角色：
1. **源角色校验**：源角色必须存在，且**禁止克隆系统内置保护角色**（无论源角色启用还是禁用，只要非内置均可作为模板被克隆）；
2. **目标角色校验**：
   - `targetCode` 经 `RoleCode.of(...)` 校验，且**禁止使用系统保留编码**；
   - `targetCode` 全库唯一，若已存在抛业务异常；
   - `targetName` 经 `RoleName.of(...)` 校验；
   - 若未传 `description`，默认继承源角色描述（若传入则以新值为准，同样遵守 ≤200 字符规则）；若未传 `sort`，默认 `0`（同样不允许 `< 0`）；
3. **默认安全初态**：克隆生成的新角色初始状态必须为 **`DISABLED`（禁用态）**，要求管理员核对完权限后再显式启用（最小权限原则）；
4. **原子持久化与关联复制**：
   - 在同一事务内：保存新角色并获取新生成的持久化主键 `newRoleId`（注意思考 `RoleGateway.save` 如何安全返回/回填自增 ID）→ 读取源角色的 `permissionIds` 和 `menuIds` → 同步写入新角色对应的权限关联与菜单关联；
   - 返回新创建角色的 `SingleResponse<RoleDTO>`（包含新生成的 `id`、标准化后的 `code`、`status = 0` 等字段）。

### 4.7 编码唯一性、并发兜底与 CQRS 分页护栏
1. **唯一性前置检查 + 并发兜底思考**：创建与克隆时先调 `RoleGateway` 检查 `code` 唯一性；数据库层已有 `uk_role_code` 唯一约束作为并发兜底（RFC 中需说明并发重名时的异常转化或处理策略）。
2. **CQRS 分页护栏**：
   - `RoleListByPageQry` 默认 `pageIndex = 1`、`pageSize = 10`；
   - `pageIndex < 1` 拦截或纠正为 1（RFC 中明确），**`pageSize` 严禁超过 `100`**（超过 `100` 或 `<= 0` 抛业务异常或校验拦截，防单次大查询打爆内存/DB）。

---

## 五、异常分级与错误码规范

1. 在 `eden-demo-cola-client` 层新增独立常量接口 **`RoleErrorCode`**（参考同仓 [UserErrorCode.java](../../../eden-demo-cola-client/src/main/java/org/ylzl/eden/demo/client/user/constant/UserErrorCode.java)），所有角色业务错误码集中定义、编码互不冲突（例如按段规划：`ROLE-404` 不存在、`ROLE-001 ~ ROLE-02x` 分别对应编码格式/名称格式/排序非法/描述超长/编码重复/系统内置保护/状态流转非法/禁用态不可授权/删除须先禁用/角色被用户占用/权限或菜单不存在/隐藏菜单不可分配/超出上限/禁止克隆内置角色/分页参数非法等）。
2. **严格区分异常级别**：
   - 所有可预期业务规则拦截：统一使用 `ClientAssert` / `ClientException`（不告警）；
   - 数据库脏状态值（如非法 `status` 码）、新增落库未成功回填主键等不可预期系统故障：统一使用 `ServerAssert` / `ServerException`（触发告警）；
   - **严禁裸抛 `IllegalArgumentException` / `RuntimeException`**。

---

## 六、架构与工程红线（CR 必审项）

1. **`client` 与 `domain` 零反向内部依赖**：严禁在 `domain` 中出现 `Mapper / DO / MyBatis / @Transactional / Controller / DTO`；严禁 `client` 引入 `domain` 或 `infrastructure`。
2. **`adapter` 足够薄**：`RoleController` 只做参数绑定、`@Valid` 校验与转发调用 `RoleService`，零业务逻辑、零 `Mapper` 注入。
3. **事务边界严格落在 `app` 层**：所有写用例（含 `cloneRole` 多表写入与 `removeRole` 级联删除）保证原子性事务（`@Transactional(rollbackFor = Exception.class)`），只读查询不开启写事务。
4. **转换器按依赖方向归层**：`RoleDO ↔ Role` 放 `infrastructure`（`RoleConvertor`），`RoleDO / Role → RoleDTO` 放 `app`（`RoleAssembler`）。
5. **代码风格与版权声明**：遵循仓库既有包结构、Lombok + MapStruct 规范，不擅自升级依赖或改动无关模块代码。

---

## 七、验收标准与测试用例矩阵

按“先内后外”顺序推进，最终须同时满足：
1. **全仓构建与既有测试零回归**：`mvn clean test -Punit-test` 全 7 个模块 `BUILD SUCCESS`（注：本仓 Spock Groovy 测试编译绑定在 Maven `-Punit-test` profile，执行全量单测请务必带上 `-Punit-test`），原有的 `user` / `menu` / `permission` / `rbac`（含 `RbacDomainServiceTest`）单测 100% 全绿；
2. **E1 新增全层单元测试覆盖（提交实现后由 Agent 编写或双方协同验收）**，至少覆盖以下核心场景：
   - **Domain 纯内存单测**：`RoleCode` 大小写标准化/非法字符/长度/系统保留判定；`RoleName` 边界；`RoleStatus.of` 正常与未知码 Fail-Fast 抛 `ServerException`；`Role` 创建/修改/启禁流转/重复启禁拦截/内置角色禁删禁停禁清空禁克隆/禁用态禁止授权/删除必须先禁用；
   - **Infrastructure 单测**：`RoleConvertor` 双向转换（含值对象拍平与重建、空值处理）；`RoleGatewayImpl` 新增回填 ID、更新、删除级联清关联、权限/菜单去重与空集合清空；
   - **App 单测**：创建（正常/保留编码拦截/重名拦截）、修改（正常/不存在）、启禁（正常/不存在/内置角色）、删除（正常/未禁用拦截/被用户占用拦截/内置角色拦截）、赋权与分配菜单（正常/重复 ID 去重/存在 `null` 元素/超 200 上限/存在缺失 ID/隐藏菜单拦截/禁用角色拦截/内置角色清空权限拦截）、克隆（正常含权限菜单复制且默认禁用/源角色不存在/源角色内置拦截/目标保留编码拦截/目标编码重复）、CQRS 分页上限校验与单条查询；
   - **Adapter 单测**：`RoleController` 全部 12 个端点的路由参数透传与响应返回；
3. **CR 后源码对标复盘**：全部测试全绿并通过 6 条架构红线 CR 后，执行 `git diff practice-lab..origin-solution` 与原作者实现逐层对照，总结架构与业务厚度的差异与收获。

---

## 八、你的下一步行动（5 步卡点工作流）

1. **Step 1（顺存量链路）**：先通读本仓完好的 `user` / `menu` / `permission` / `rbac` 链路代码与保留的 `RoleMapper` / `RoleDO`；
2. **Step 2（写 1 页 RFC）**：新建 `docs/requirements/E1-角色聚合主链路挖空补全/02-RFC技术方案.md`，列出 5 层类清单、核心方法设计、`RoleErrorCode` 编码表、事务边界、`cloneRole` 主键回填方案及测试用例设计；
3. **Step 3（RFC 评审卡点）**：把 RFC 发给我评审，过审后再动手敲代码（过程中若对 PRD 任意规则有疑问或想调整补充，随时讨论修订本 PRD）。
