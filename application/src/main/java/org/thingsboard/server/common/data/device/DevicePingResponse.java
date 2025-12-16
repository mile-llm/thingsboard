/**
 * Copyright © 2016-2025 The Thingsboard Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.thingsboard.server.common.data.device;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Device ping response containing reachability status")
public class DevicePingResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "Device UUID", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("deviceId")
    private String deviceId;

    @Schema(description = "Whether the device is currently reachable", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("reachable")
    private boolean reachable;

    @Schema(description = "Last seen timestamp in milliseconds", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("lastSeen")
    private Long lastSeen;

    @Schema(description = "Human readable last seen time")
    @JsonProperty("lastSeenFormatted")
    private String lastSeenFormatted;

    @Schema(description = "Additional status message")
    @JsonProperty("message")
    private String message;
}
