package com.epsilon.inventario.ventas;

import java.math.BigInteger;

public class RunToApply {
    public static void main(String[] args){
        int opcion=64;
        int i=0;
        BigInteger suma=new  BigInteger("1");
        while(i<opcion){
            i++;
            suma=suma.multiply(BigInteger.valueOf(2));
            System.out.println(suma.intValue());
        }
        System.out.println("total: "+suma.intValue());
    }
}
