package com.yukong.droneorderservice.feign.dto;

/**
 * 注意：此类已废弃，不应该再使用。
 * 请直接使用 com.yukong.dronecommon.dto.UserDTO 进行服务间通信，
 * 以确保数据结构一致性并减少维护成本。
 * 
 * @deprecated 请使用 {@link com.yukong.dronecommon.dto.UserDTO} 替代
 */
@Deprecated
public class UserDTO extends com.yukong.dronecommon.dto.UserDTO {
    // 继承公共模块的UserDTO，保持兼容性
}
