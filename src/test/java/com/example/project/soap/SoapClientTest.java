package com.example.project.soap;

import jakarta.xml.soap.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SoapClientTest {

    private SoapClient soapClient;

    @BeforeEach
    void setUp() {
        soapClient = new SoapClient();
    }

    @Test
    void callSoap_returnsResponseFromConnection() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);
        SOAPMessage mockResponse = mock(SOAPMessage.class);

        MimeHeaders mimeHeaders = new MimeHeaders();
        SOAPMessage realRequest = buildRealSoapMessage("2024-01-01", "2024-01-31");

        when(mockFactory.createConnection()).thenReturn(mockConnection);
        when(mockConnection.call(any(SOAPMessage.class), eq("http://192.168.0.100:90/iclock/WebAPIService.asmx")))
                .thenReturn(mockResponse);
        when(mockResponse.getMimeHeaders()).thenReturn(mimeHeaders);
        doNothing().when(mockResponse).writeTo(any());

        try (MockedStatic<SOAPConnectionFactory> factoryStatic = mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);

            SOAPMessage result = soapClient.callSoap("2024-01-01", "2024-01-31");

            assertNotNull(result);
            assertSame(mockResponse, result);
            verify(mockConnection).call(any(SOAPMessage.class), eq("http://192.168.0.100:90/iclock/WebAPIService.asmx"));
        }
    }

    @Test
    void callSoap_throwsException_whenConnectionFails() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);

        when(mockFactory.createConnection()).thenReturn(mockConnection);
        when(mockConnection.call(any(SOAPMessage.class), any()))
                .thenThrow(new SOAPException("Connection refused"));

        try (MockedStatic<SOAPConnectionFactory> factoryStatic = mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);

            Exception exception = assertThrows(Exception.class, () ->
                    soapClient.callSoap("2024-01-01", "2024-01-31"));

            assertEquals("Connection refused", exception.getMessage());
        }
    }

    @Test
    void callSoap_throwsException_whenFactoryCreationFails() throws Exception {
        try (MockedStatic<SOAPConnectionFactory> factoryStatic = mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance)
                    .thenThrow(new SOAPException("Factory unavailable"));

            Exception exception = assertThrows(Exception.class, () ->
                    soapClient.callSoap("2024-01-01", "2024-01-31"));

            assertEquals("Factory unavailable", exception.getMessage());
        }
    }

    @Test
    void callSoap_sendsRequestToCorrectEndpoint() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);
        SOAPMessage mockResponse = mock(SOAPMessage.class);
        MimeHeaders mimeHeaders = new MimeHeaders();

        when(mockFactory.createConnection()).thenReturn(mockConnection);
        when(mockConnection.call(any(SOAPMessage.class), any())).thenReturn(mockResponse);
        when(mockResponse.getMimeHeaders()).thenReturn(mimeHeaders);
        doNothing().when(mockResponse).writeTo(any());

        try (MockedStatic<SOAPConnectionFactory> factoryStatic = mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);

            soapClient.callSoap("2024-06-01", "2024-06-30");

            ArgumentCaptor<Object> urlCaptor = ArgumentCaptor.forClass(Object.class);
            verify(mockConnection).call(any(SOAPMessage.class), urlCaptor.capture());
            assertEquals("http://192.168.0.100:90/iclock/WebAPIService.asmx", urlCaptor.getValue());
        }
    }

    @Test
    void callSoap_buildsRequestWithCorrectDateRange() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);
        SOAPMessage mockResponse = mock(SOAPMessage.class);
        MimeHeaders mimeHeaders = new MimeHeaders();

        when(mockFactory.createConnection()).thenReturn(mockConnection);
        when(mockResponse.getMimeHeaders()).thenReturn(mimeHeaders);
        doNothing().when(mockResponse).writeTo(any());

        ArgumentCaptor<SOAPMessage> requestCaptor = ArgumentCaptor.forClass(SOAPMessage.class);
        when(mockConnection.call(requestCaptor.capture(), any())).thenReturn(mockResponse);

        try (MockedStatic<SOAPConnectionFactory> factoryStatic = mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(