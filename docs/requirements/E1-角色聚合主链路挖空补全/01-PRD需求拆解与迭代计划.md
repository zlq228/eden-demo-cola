# E1 需求拆解与迭代计划（公司级小 Story 分步交付版）

> **文档定位**：将总需求文档 [01-PRD需求说明书.md](./01-PRD需求说明书.md) 中的 12 个能力拆解为 **5 个独立、可闭环、可单独测试验收的小迭代（`E1-1` ~ `E1-5`）**。  
> **执行原则**：像真实公司敏捷迭代一样，**一次只领 1 张 Story 卡**，走完“写迷你 RFC → 评审 → 5 层手敲 → 单测全绿 → CR”再领下一张，不一口气铺大摊子。

---

## 一、5 个迭代 Story 总览看板

| Story 编号 | 迭代主题 | 包含接口（数量） | 本次核心训练点 | 当前状态 |
| :---: | :--- | :--- | :--- | :---: |
| **`E1-1`** | **角色创建与修改（地基闭环）** | `createRole`、`modifyRole`（2 写） | 打通 `role` 跨 5 层骨架；双值对象自校验；`RoleStatus` Fail-Fast；系统保留编码禁建；编码不可修改；点绿 `RbacDomainServiceTest` | 🟡 **当前待做** |
| **`E1-2`** | **角色详情与分页查询（CQRS 读直通）** | `getRoleById`、`listRoleByPage`（2 读） | CQRS 读直通（`QryExe → RoleMapper + RoleAssembler` 不绕 `domain`）；分页 `pageSize ≤ 100` 防 OOM 护栏 | ⬜ 待启动 |
| **`E1-3`** | **角色启禁用状态机与安全删除** | `enableRole`、`disableRole`、`removeRole`（3 写） | 充血状态机守卫；内置角色禁停/禁删；先停用再删除防线；调用跨聚合 `RbacDomainService` 校验占用；事务内级联删 | ⬜ 待启动 |
| **`E1-4`** | **角色授权管理（权限 & 菜单读写）** | `assignPermissions`、`assignMenus`、`getRolePermissions`、`getRoleMenus`（2 写 + 2 读） | 禁用态写保护；内置角色禁清空权限；ID 去重 + `null` 拦截 + 200 上限 + 跨聚合存在性/隐藏菜单校验；空关联短路读与树组装 | ⬜ 待启动 |
| **`E1-5`** | **角色克隆（进阶业务压轴）** | `cloneRole`（1 进阶写） | 源角色防内置克隆；新角色默认 `DISABLED` 态；**持久化新增回填自增 ID**；原子复制主表 + 权限 + 菜单；返回 `SingleResponse<RoleDTO>` | ⬜ 待启动 |

> **总和核对**：5 个 Story 合计 `8 写 + 4 读 = 12 个接口`，100% 覆盖总 PRD 全部需求与大厂生产级红线。

---

## 二、当前领卡：`E1-1` 角色创建与修改（详细任务卡）

> **本次只做这一张卡！其余 4 张卡的接口、Cmd/Qry、Exe、Controller 路由全部暂不编写。**

### 2.1 接口契约（仅 2 个）

| 序号 | 能力 | HTTP 路由 | 核心入参 | 返回值 |
| :---: | :--- | :--- | :--- | :--- |
| W1 | 创建角色 | `POST /api/roles` | `code`（必填）, `name`（必填）, `description`（选填）, `sort`（选填） | `Response` |
| W2 | 修改角色 | `PUT /api/roles/{id}` | 路径 `id`（必填）, Body：`name`（选填）, `description`（选填）, `sort`（选填） | `Response` |

### 2.2 本次必须落地的业务规则（只做这几条）

1. **双值对象自校验与标准化（`domain/role/valueobject`）**：
   - `RoleCode`：非空白 → `trim().toUpperCase()` → 校验正则 `^[A-Z][A-Z0-9_]{1,29}$`；提供系统保留判定 `isSystemReserved()`（等于 `"SUPER_ADMIN"` 或以 `"SYS_"` 开头）。
   - `RoleName`：非空白 → `trim()` → 长度必须在 `2 ~ 50` 之间。
2. **状态枚举 Fail-Fast 解析（`domain/role/entity/RoleStatus`）**：
   - `RoleStatus.of(Integer code)` 遇到 `null` 或未知编码，**禁止静默返回 `DISABLED`**，必须用 `ServerAssert` / 抛 `ServerException` Fail-Fast 阻断脏数据。
3. **创建角色（`createRole`）规则**：
   - **禁止人工创建系统保留编码角色**（即 `RoleCode.isSystemReserved()` 为 `true` 时直接抛业务异常）；
   - `code` 全库唯一（通过 `RoleGateway` 检查，已存在抛业务异常）；
   - `sort` 为 `null` 时默认 `0`，显式传入 `< 0` 抛业务异常；
   - `description` 超过 200 字符抛业务异常；
   - 新创建角色默认状态为 `ENABLED`，自动填充 `createdAt` / `updatedAt`。
4. **修改角色（`modifyRole`）规则**：
   - 目标角色不存在抛业务异常（**统一使用 `ClientAssert` + `RoleErrorCode`，严禁裸抛 `IllegalArgumentException`**）；
   - **角色编码 `code` 不可修改**（修改入参不接收 `code`）；
   - `name` 非 `null` 时经 `RoleName.of(...)` 校验后更新（为 `null` 则保持原名称不变）；
   - `description` 更新时仍受 `≤ 200` 字符校验；`sort` 非 `null` 时受 `≥ 0` 校验；同步刷新 `updatedAt`；
   - 系统内置保护角色允许修改名称/描述/排序。
5. **跨聚合兼容顺带点绿**：
   - 补全挖空骨架中 `Role.reconstitute(...)`、`Role.isEnabled()`、`RoleConvertor` 双向转换以及 `RoleGatewayImpl`（含已保留的 4 个跨聚合读方法 + 本次新增的保存/查单条/编码判重方法）；
   - 做完 `domain` 后，既有跨聚合测试 `RbacDomainServiceTest` 须立刻从红转绿。

### 2.3 本次 5 层改动最小范围（不要多写）
- **`client`**：`RoleErrorCode`（先定义本迭代需要的错误码）、`RoleAddCmd`、`RoleModifyCmd`、`RoleService`（只声明 `createRole` / `modifyRole` 2 个方法）。
- **`domain`**：补全 `RoleCode`、`RoleName`、`RoleStatus`、`Role`（`create` / `reconstitute` / `updateInfo` / `isEnabled`）、`RoleGateway`（在保留的 4 个读方法上，只追加本次需要的保存/按 ID 查/按编码判重方法）。
- **`infrastructure`**：补全 `RoleConvertor`（`DO ↔ Role`）、新建 `RoleGatewayImpl`（实现 `RoleGateway` 当前所有方法，注意基于已有 `RoleMapper / RolePermissionMapper / RoleMenuMapper`）。
- **`app`**：`RoleServiceImpl`（含 `@Transactional(rollbackFor = Exception.class)`）、`RoleAddCmdExe`、`RoleModifyCmdExe`。
- **`adapter`**：`RoleController`（只暴露 `POST /api/roles` 和 `PUT /api/roles/{id}` 2 个端点）。

### 2.4 `E1-1` 验收标准
1. `mvn clean test -Punit-test` 全 7 模块 `BUILD SUCCESS`，既有 `user / menu / permission / rbac`（含 `RbacDomainServiceTest`）**88/88 全绿**；
2. 补齐 `E1-1` 单元测试（覆盖值对象边界、`RoleStatus` Fail-Fast、`Role` 创建/修改/保留编码拦截/负排序/超长描述、`RoleConvertor`、`RoleGatewayImpl`、`RoleAddCmdExe`/`RoleModifyCmdExe`、`RoleController`）全部通过；
3. 通过 6 条架构红线 Code Review（无反向依赖、无魔法错误码、无裸抛 `IllegalArgumentException`、无贫血脚本）。

---

## 三、后续 4 张 Story 卡速览（做完 `E1-1` 再逐张领）

### Story `E1-2`：角色详情与分页查询（CQRS 读直通）
- **接口（2 个）**：`GET /api/roles/{id}`（`getRoleById`）、`GET /api/roles`（`listRoleByPage`）。
- **核心规则**：
  - 全部走 **CQRS 读直通**（`QryExe` 直接注入 `RoleMapper` + `RoleAssembler`，不绕 `domain` 聚合）；
  - `getRoleById` 查不到抛业务异常（`RoleErrorCode.ROLE_NOT_FOUND`）；
  - `listRoleByPage` 支持 `code`/`name` 模糊查询、`status` 精确筛选、按 `sort` 升序；强制分页护栏（`pageIndex ≥ 1`，`1 ≤ pageSize ≤ 100`，越界拦截防 OOM）。
- **新增范围**：`RoleByIdQry`、`RoleListByPageQry`、`RoleAssembler`、`RoleByIdQryExe`、`RoleListByPageQryExe`，并在 `RoleService` / `RoleServiceImpl` / `RoleController` 追加 2 个方法。

### Story `E1-3`：角色启禁用状态机与安全删除
- **接口（3 个）**：`PUT /api/roles/{id}/enable`、`PUT /api/roles/{id}/disable`、`DELETE /api/roles/{id}`。
- **核心规则**：
  - `enable()`：仅 `DISABLED → ENABLED` 合法，重复启用抛业务异常；
  - `disable()`：系统内置角色禁止禁用；仅 `ENABLED → DISABLED` 合法，重复禁用抛业务异常；
  - `removeRole` 三道防线（缺一不可）：① 非系统内置角色（聚合根守卫）→ ② 当前必须已处于 `DISABLED` 状态（先停用再删除，聚合根守卫）→ ③ 调 `RbacDomainService.isRoleInUse(roleId)` 确认无用户绑定 → 事务内原子清理 `demo_role_permission`、`demo_role_menu` 与 `demo_role`。
- **新增范围**：`RoleStatusCmd`、`RoleRemoveCmd`、`RoleEnableCmdExe`、`RoleDisableCmdExe`、`RoleRemoveCmdExe`，扩展 `Role` 状态机/删除守卫方法与 `RoleGateway.deleteById`。

### Story `E1-4`：角色授权管理（权限与菜单分配 + 关联查询）
- **接口（4 个）**：`PUT /api/roles/{id}/permissions`、`PUT /api/roles/{id}/menus`、`GET /api/roles/{id}/permissions`、`GET /api/roles/{id}/menus`。
- **核心规则**：
  - 写保护：目标角色必须存在且处于 **`ENABLED`** 状态（禁用态禁止授权，聚合根校验）；系统内置角色禁止清空全部权限；
  - 防脏写与护栏：列表禁止含 `null` 元素；自动保序去重防联合主键冲突；去重后单角色上限 **200 条**；空列表表示清空；
  - 批量存在性校验：调 `PermissionGateway.findByIds` 校验权限全部存在；调 `MenuGateway.findByIds` 校验菜单全部存在且全部可见（`Menu#isVisible()`）；
  - 关联查询：校验角色存在 → 空关联直接返回空列表（不发 `IN ()`）→ 复用 `PermissionAssembler` / `MenuAssembler` 组装返回（菜单树仅展示可见菜单）。
- **新增范围**：`RoleAssignPermissionsCmd`、`RoleAssignMenusCmd`、`RolePermissionsQry`、`RoleMenusQry`，对应 2 个 `CmdExe` + 2 个 `QryExe`，扩展 `RoleGateway` 关联覆写方法。

### Story `E1-5`：角色克隆（进阶压轴业务）
- **接口（1 个）**：`POST /api/roles/{id}/clone`（`cloneRole`，返回 `SingleResponse<RoleDTO>`）。
- **核心规则**：
  - 源角色必须存在且**禁止克隆系统内置保护角色**；
  - 目标编码经 `RoleCode.of(...)` 校验、禁止使用系统保留编码、且全库唯一；
  - 未传 `description` 默认继承源角色描述（传了则校验 `≤ 200` 字符）；未传 `sort` 默认 `0`（传了则校验 `≥ 0`）；
  - **新角色默认 `DISABLED`（禁用态）**；
  - 同一事务内原子保存新角色并安全获取回填主键 `newRoleId`（未成功回填抛 `ServerException`），同步复制源角色的权限与菜单关联，返回新角色的 `RoleDTO`。
- **新增范围**：`RoleCloneCmd`、`RoleCloneCmdExe`，扩展 `Role` 克隆工厂方法、`RoleGateway.save` 回填/返回持久化结果、以及 `RoleAssembler`（`Role → RoleDTO` 装配）。

---

## 四、现在的下一步（极简起步）

现在**只需要聚焦 `E1-1`（创建角色 + 修改角色）**：
1. 顺一下同仓参考代码（重点看 `Menu` 或 `User` 的创建/修改链路即可，10 分钟搞定）；
2. 新建 `docs/requirements/E1-角色聚合主链路挖空补全/02-RFC-E1-1-角色创建与修改.md`，写一份**半页到一页的迷你 RFC**（只覆盖 `E1-1` 的 5 层类清单、核心方法、错误码与测试用例）；
3. 发给我做 **Step 3 架构评审**，过审后立刻手敲 `E1-1`！
