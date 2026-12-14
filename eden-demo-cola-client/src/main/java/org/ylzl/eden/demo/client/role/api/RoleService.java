package org.ylzl.eden.demo.client.role.api;

import org.ylzl.eden.cola.dto.Response;
import org.ylzl.eden.demo.client.role.dto.command.RoleAddCmd;

import javax.validation.Valid;

/**
 * 角色领域业务接口
 *
 */
public interface RoleService {

	Response createRole(@Valid RoleAddCmd cmd);
}
