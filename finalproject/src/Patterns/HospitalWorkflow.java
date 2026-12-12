/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patterns;

/**
 *
 * @author lenovo
 */


public abstract class HospitalWorkflow {

    public final boolean execute() {

        if (!validate()) {
            System.out.println("Validation Failed");
            return false;
        }

        if (!process()) {
            System.out.println("Process Failed");
            return false;
        }

        complete();

        return true;
    }

    protected abstract boolean validate();

    protected abstract boolean process();

    protected void complete() {
        System.out.println("Workflow Completed Successfully");
    }
}