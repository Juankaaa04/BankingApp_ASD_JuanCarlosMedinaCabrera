package ie.atu.banking;

import ie.atu.banking.exception.BankingException;
import ie.atu.banking.service.Bank;

/*
 * An initial assessment of the code revealed that it is structured primarily into three parts: 
 * the model, the logic, and the storage. A more in-depth evaluation led to the conclusion that 
 * combining these three parts into a single file was inefficient. Consequently, 
 * during the code refactoring process, they were separated into three distinct components.
 * 
 * Furthermore, to improve the application's performance, two separate classes were added 
 * to handle input validation and response management.
 */
public class BankingApp {

    private BankingApp() {	
    }

    public static void main(String[] args) {
        Bank bank = new Bank();
        
        // Add accounts
        bank.addAccount("Alice", 1000);
        bank.addAccount("Bob", 500);
        
        // Deposits
        bank.deposit("Alice", 200);
        System.out.println("Alice's balance after depositing 200: " + bank.getBalance("Alice"));
        
        // Withdrawals
        bank.withdraw("Bob", 300);
        System.out.println("Bob's balance after withdrawing 300: " + bank.getBalance("Bob"));

        // The loan is credited to Alice's balance.
        bank.approveLoan("Alice", 400);
        System.out.println("Alice's loan after approval: " + bank.getLoan("Alice"));
        System.out.println("Alice's balance: " + bank.getBalance("Alice"));

        // The repayment is debited from Alice's balance.
        bank.repayLoan("Alice", 200);
        System.out.println("Alice's loan after repaying 200: " + bank.getLoan("Alice"));
        System.out.println("Alice's balance: " + bank.getBalance("Alice"));
        System.out.println("Total deposits in the bank: " + bank.getTotalDeposits());
        System.out.println("Total loans outstanding: " + bank.getTotalLoans());
        System.out.println("Still available for loans: " + bank.getAvailableFundsForLoans());

        // Example of rejected withdrawal
        try {
            bank.withdraw("Bob", 10000);
        }
        catch (BankingException e) {
            System.out.println("Withdrawal rejected: " + e.getMessage());
        }
    }
}

/*
 * To contrast and justify the decisions made in the work, several academic works on software quality and testing in Java were consulted. 
 * The work of Fontela (2013) served as a theoretical basis to understand refactoring as an improvement in the structure of the code that 
 * does not alter its observable behavior, and the importance of having automated tests that guarantee this; This criterion was applied by 
 * preserving the original logic of the application while reorganizing it into classes with a single responsibility. The works of Serralta 
 * Jamard (2025) and Pisonero Díaz and Vicente Vázquez (2024) offered examples of how to document a refactoring in Java projects with Maven 
 * and how to separate the business logic from data access through a repository, a structure similar to that adopted with the Bank and 
 * AccountRepository classes. Finally, the works of Catalán Bernal (2024), Jiménez Calderón (2020) and Anjum (2022) helped to specify the 
 * concepts of unit testing, integration testing and code coverage, which underlie the organization of the test battery and the use of JaCoCo 
 * to measure its scope.
 * 
 * Anjum, M. M. A. (2022). Testing automatizado de módulo de promociones [Trabajo Final de Grado, Universitat Politècnica de Catalunya]. CORE. https://core.ac.uk/download/491493058.pdf
 * Catalán Bernal, J. (2024). Herramienta para la medición automática de cobertura de código mediante la técnica de caminos con profundidad de nivel 2 en Java [Trabajo Fin de Grado, Universidad de Zaragoza]. Zaguán. https://zaguan.unizar.es/record/149437/files/TAZ-TFG-2024-4065.pdf
 * Fontela, M. C. (2013). Cobertura entre pruebas a distintos niveles para refactorizaciones más seguras [Tesis de maestría, Universidad Nacional de La Plata]. CORE. https://core.ac.uk/download/15784962.pdf
 * Jiménez Calderón, M. (2020). Ingeniería de pruebas: Aplicación, alcance y rendimiento en un banco de test para una aplicación cliente-servidor [Trabajo Fin de Grado, Universidad de Sevilla]. https://biblus.us.es/bibing/proyectos/abreproy/93074/fichero/TFG-3074+JIM%C3%89NEZ+CALDER%C3%93N%2C+MARIO.pdf
 * Pisonero Díaz, I., y de Vicente Vázquez, J. (2024). DBCASE 4.0 [Trabajo Fin de Grado, Universidad Complutense de Madrid]. Docta Complutense. https://docta.ucm.es/bitstreams/e6b930a4-433e-4e21-aaa3-40364bac4c55/download
 * Serralta Jamard, M. (2025). Aplicación de metodologías de calidad software en el desarrollo de un juego web online [Trabajo Fin de Grado, Universidad Rey Juan Carlos]. https://codeurjc-students.github.io/tfg-webpage/tfgs/2025/06-aplicacion-metodologias-calidad-software-desarrollo-juego/2024-25-ETSII-A-2033-2033037-m.serralta.2016-MEMORIA.pdf
 */
