package org.thingsboard.server.common.data.device;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Response object for device ping endpoint
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "Device ping response containing reachability status")
public class DevicePingResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "Device UUID", required = true)
    @JsonProperty("deviceId")
    private String deviceId;

    @ApiModelProperty(value = "Whether the device is currently reachable", required = true)
    @JsonProperty("reachable")
    private boolean reachable;

    @ApiModelProperty(value = "Last seen timestamp in milliseconds", required = true)
    @JsonProperty("lastSeen")
    private Long lastSeen;

    @ApiModelProperty(value = "Human readable last seen time")
    @JsonProperty("lastSeenFormatted")
    private String lastSeenFormatted;

    @ApiModelProperty(value = "Additional status message")
    @JsonProperty("message")
    private String message;
}
