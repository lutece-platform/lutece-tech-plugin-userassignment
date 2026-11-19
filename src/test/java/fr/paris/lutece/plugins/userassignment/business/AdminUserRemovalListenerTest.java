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
import java.time.LocalDateTime;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.test.LuteceTestCase;

/**
 * The deletion of a back office user is refused while the user has active assignments
 */
public class AdminUserRemovalListenerTest extends LuteceTestCase
{
    private static final int ID_USER = 987654;
    private static final String RESOURCE_TYPE = "removal_listener_test";

    @Test
    public void testActiveAssignmentRefusesTheDeletion( )
    {
        AdminUserRemovalListener listener = new AdminUserRemovalListener( );
        String strIdUser = Integer.toString( ID_USER );
        assertTrue( listener.canBeRemoved( strIdUser ) );

        ResourceUser resourceUser = createAssignment( 1 );
        try
        {
            assertFalse( listener.canBeRemoved( strIdUser ) );
            assertTrue( listener.getRemovalRefusedMessage( strIdUser, Locale.ENGLISH ).startsWith( "1 active assignment" ),
                    listener.getRemovalRefusedMessage( strIdUser, Locale.ENGLISH ) );

            ResourceUserHome.deactivate( resourceUser );
            assertTrue( listener.canBeRemoved( strIdUser ) );
        }
        finally
        {
            ResourceUserHome.deleteByResource( 1, RESOURCE_TYPE );
        }
    }

    @Test
    public void testIdThatIsNotANumberIsNotRefused( )
    {
        assertTrue( new AdminUserRemovalListener( ).canBeRemoved( "abc" ) );
    }

    private ResourceUser createAssignment( int nIdResource )
    {
        ResourceUser resourceUser = new ResourceUser( );
        resourceUser.setIdResource( nIdResource );
        resourceUser.setResourceType( RESOURCE_TYPE );
        resourceUser.getAdminUser( ).setUserId( ID_USER );
        resourceUser.setDateAssignment( Timestamp.valueOf( LocalDateTime.now( ).withNano( 0 ) ) );
        resourceUser.setActive( true );
        return ResourceUserHome.create( resourceUser );
    }
}
