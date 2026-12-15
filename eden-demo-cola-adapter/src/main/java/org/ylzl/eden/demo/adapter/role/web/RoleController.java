package org.ylzl.eden.demo.adapter.role.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.ylzl.eden.cola.dto.Response;
import org.ylzl.eden.demo.adapter.constant.API;
import org.ylzl.eden.demo.client.role.api.RoleService;
import org.ylzl.eden.demo.client.role.dto.command.RoleAddCmd;

import javax.validation.Valid;

/**
 * 角色领域控制器
 *
 */
@Slf4j
@RequestMapping(API.WEB_API_PATH + "/roles")
@RestController
public class RoleController {

	@Autowired
	private RoleService roleService;

	@PostMapping
	public Response createRole(@Valid @RequestBody RoleAddCmd cmd) {
		return roleService.createRole(cmd);
	}

}
