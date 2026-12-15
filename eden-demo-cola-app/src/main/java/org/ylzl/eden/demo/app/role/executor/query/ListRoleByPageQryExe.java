package org.ylzl.eden.demo.app.role.executor.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.ylzl.eden.cola.dto.PageResponse;
import org.ylzl.eden.demo.app.role.assembler.RoleAssembler;
import org.ylzl.eden.demo.client.role.constant.RoleErrorCode;
import org.ylzl.eden.demo.client.role.dto.RoleDTO;
import org.ylzl.eden.demo.client.role.dto.query.ListRoleByPageQry;
import org.ylzl.eden.demo.infrastructure.role.database.RoleMapper;
import org.ylzl.eden.demo.infrastructure.role.database.dataobject.RoleDO;
import org.ylzl.eden.spring.framework.error.ClientAssert;

/**
 * 分页查询角色执行器（CQRS 读直通）
 */
@Slf4j
@Component
public class ListRoleByPageQryExe {

	private static final int MAX_PAGE_SIZE = 100;

	@Autowired
	private RoleMapper roleMapper;
	@Autowired
	private RoleAssembler roleAssembler;

	public PageResponse<RoleDTO> execute(ListRoleByPageQry qry) {
		ClientAssert.isTrue(qry.getPageIndex() >= 1,
			RoleErrorCode.ROLE_PAGE_PARAM_INVALID, "分页参数不合法，页码不能小于1");
		ClientAssert.isTrue(qry.getPageSize() >= 1 && qry.getPageSize() <= MAX_PAGE_SIZE,
			RoleErrorCode.ROLE_PAGE_PARAM_INVALID, "分页参数不合法，单页行数须在 1 ~ 100 之间");

		LambdaQueryWrapper<RoleDO> wrapper = new LambdaQueryWrapper<>();
		if (StringUtils.isNotBlank(qry.getCode())) {
			wrapper.like(RoleDO::getCode, qry.getCode().trim());
		}
		if (StringUtils.isNotBlank(qry.getName())) {
			wrapper.like(RoleDO::getName, qry.getName().trim());
		}
		if (qry.getStatus() != null) {
			wrapper.eq(RoleDO::getStatus, qry.getStatus());
		}
		wrapper.orderByAsc(RoleDO::getSort);

		IPage<RoleDO> page = roleMapper.selectPage(
			new Page<>(qry.getPageIndex(), qry.getPageSize()), wrapper);

		return PageResponse.of(
			roleAssembler.toDTOList(page.getRecords()),
			(int) page.getTotal(),
			qry.getPageSize(),
			qry.getPageIndex()
		);
	}
}
