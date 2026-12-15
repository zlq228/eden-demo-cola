package org.ylzl.eden.demo.infrastructure.role.gateway;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.ylzl.eden.demo.domain.role.entity.Role;
import org.ylzl.eden.demo.domain.role.gateway.RoleGateway;
import org.ylzl.eden.demo.domain.role.valueobject.RoleCode;
import org.ylzl.eden.demo.infrastructure.role.database.RoleMapper;
import org.ylzl.eden.demo.infrastructure.role.database.RoleMenuMapper;
import org.ylzl.eden.demo.infrastructure.role.database.RolePermissionMapper;
import org.ylzl.eden.demo.infrastructure.role.database.convertor.RoleConvertor;
import org.ylzl.eden.demo.infrastructure.role.database.dataobject.RoleDO;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class RoleGatewayImpl implements RoleGateway {

	@Autowired
	private RoleConvertor roleConvertor;
	@Autowired
	private RoleMapper roleMapper;
	@Autowired
	private RolePermissionMapper rolePermissionMapper;
	@Autowired
	private RoleMenuMapper roleMenuMapper;

	@Override
	public void save(Role role) {
		RoleDO roleDO = roleConvertor.toDataObject(role);
		if (role.getId() == null) {
			roleMapper.insert(roleDO);
		} else {
			roleMapper.updateById(roleDO);
		}
	}

	@Override
	public Optional<Role> findById(Long id) {
		RoleDO roleDO = roleMapper.selectById(id);
		return Optional.ofNullable(roleConvertor.toEntity(roleDO));
	}

	@Override
	public boolean existsByCode(RoleCode code) {
		return roleMapper.countByCode(code.getValue()) > 0;
	}

	@Override
	public void deleteById(Long id) {
		rolePermissionMapper.deleteByRoleId(id);
		roleMenuMapper.deleteByRoleId(id);
		roleMapper.deleteById(id);
	}

	@Override
	public void saveRolePermissions(Long roleId, List<Long> permissionIds) {
		rolePermissionMapper.deleteByRoleId(roleId);
		if (permissionIds != null && !permissionIds.isEmpty()) {
			rolePermissionMapper.batchInsert(roleId, permissionIds);
		}
	}

	@Override
	public void saveRoleMenus(Long roleId, List<Long> menuIds) {
		roleMenuMapper.deleteByRoleId(roleId);
		if (menuIds != null && !menuIds.isEmpty()) {
			roleMenuMapper.batchInsert(roleId, menuIds);
		}
	}

	@Override
	public List<Role> findByIds(List<Long> ids) {
		if (ids == null || ids.isEmpty()) {
			return Collections.emptyList();
		}
		return roleMapper.selectByIds(ids).stream()
			.map(roleConvertor::toEntity)
			.collect(Collectors.toList());
	}

	@Override
	public boolean isUsedByUser(Long roleId) {
		return roleMapper.countUserByRoleId(roleId) > 0;
	}

	@Override
	public List<Long> findPermissionIdsByRoleId(Long roleId) {
		return rolePermissionMapper.selectPermissionIdsByRoleId(roleId);
	}

	@Override
	public List<Long> findMenuIdsByRoleId(Long roleId) {
		return roleMenuMapper.selectMenuIdsByRoleId(roleId);
	}
}
