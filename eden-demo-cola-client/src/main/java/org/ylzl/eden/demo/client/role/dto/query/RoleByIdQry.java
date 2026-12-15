package org.ylzl.eden.demo.client.role.dto.query;

import lombok.*;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 按ID查询角色详情
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
@Data
public class RoleByIdQry implements Serializable {

	/** 角色ID */
	@NotNull(message = "角色ID不能为空")
	private Long id;
}
