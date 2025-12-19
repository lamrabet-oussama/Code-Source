package com.oussamalamrabet.hotel.common.service;

import com.oussamalamrabet.hotel.common.model.ClientUser;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface AuthenticationClientService extends Remote {

    ClientUser login(String email, String password) throws RemoteException;

    void logout(String email) throws RemoteException;

    boolean isSessionActive(String email) throws RemoteException;

    boolean verifierPermission(String email, String permission) throws RemoteException;

    ClientUser getClientUserByEmail(String email) throws RemoteException;
}

