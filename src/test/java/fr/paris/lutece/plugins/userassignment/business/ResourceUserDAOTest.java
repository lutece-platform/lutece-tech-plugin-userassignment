/*
 * Copyright (c) 2002-2026, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.userassignment.business;

import java.sql.Timestamp;
import java.util.List;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.test.LuteceTestCase;

/**
 * Tests of {@link ResourceUserDAO}
 */
public class ResourceUserDAOTest extends LuteceTestCase
{
    private static final int ID_USER = 876543;
    private static final int ID_RESOURCE = 2;
    private static final String RESOURCE_TYPE = "resource_user_dao_test";

    /**
     * An assignment created without a date gets the current time: the column is NOT NULL and PostgreSQL rejects a NULL
     */
    @Test
    public void testInsertWithoutDateUsesTheCurrentTime( )
    {
        ResourceUser resourceUser = new ResourceUser( );
        resourceUser.setIdResource( ID_RESOURCE );
        resourceUser.setResourceType( RESOURCE_TYPE );
        resourceUser.getAdminUser( ).setUserId( ID_USER );
        resourceUser.setActive( true );

        long lBefore = System.currentTimeMillis( ) - 1000;
        try
        {
            ResourceUserHome.create( resourceUser );

            List<ResourceUser> listResources = ResourceUserHome.findByUser( ID_USER, RESOURCE_TYPE );
            assertEquals( 1, listResources.size( ) );
            Timestamp dateAssignment = listResources.get( 0 ).getDateAssignment( );
            assertNotNull( dateAssignment );
            assertTrue( dateAssignment.getTime( ) >= lBefore, "the assignment date is the current time: " + dateAssignment );
            assertTrue( listResources.get( 0 ).isActive( ) );
        }
        finally
        {
            ResourceUserHome.deleteByResource( ID_RESOURCE, RESOURCE_TYPE );
        }
    }
}
