/*
 * Copyright (C) 2026 AbsoluteNanoKernels
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */


package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

///
/// Data Transfer Object for authenticated user information.
///
public class AuthenticatedUserDto {

    /// The Switch authentication ID of the authenticated user.
    private final String switchId;

    /// The username of the authenticated user.
    private final String username;

    ///
    /// Constructs an AuthenticatedUserDto.
    ///
    /// @param switchId the Switch authentication ID
    /// @param username the username of the user
    ///
    public AuthenticatedUserDto(final String switchId, final String username) {
        this.switchId = switchId;
        this.username = username;
    }

    ///
    /// Returns the Switch authentication ID.
    ///
    /// @return the Switch ID
    ///
    public String getSwitchId() {
        return switchId;
    }

    ///
    /// Returns the username.
    ///
    /// @return the username
    ///
    public String getUsername() {
        return username;
    }
}