package HelloWorldServer;

import org.omg.CORBA.ORB;
import org.omg.CosNaming.NameComponent;
import org.omg.CosNaming.NamingContextExt;
import org.omg.CosNaming.NamingContextExtHelper;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAHelper;

public class Main {
    public static void main(String[] args) {
        try {
            // Initialisation de l'ORB
            ORB orb = ORB.init(args, null);

            // Récupération du RootPOA et activation de son gestionnaire
            POA rootpoa = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootpoa.the_POAManager().activate();

            // Création du servant (implémentation du HelloWorld)
            HelloServant helloservant = new HelloServant();
            helloservant.setOrb(orb);

            // Liaison du servant à une référence CORBA
            org.omg.CORBA.Object ref = rootpoa.servant_to_reference(helloservant);

            // Enregistrement dans le service de noms
            org.omg.CORBA.Object objRef = orb.resolve_initial_references("NameService");
            NamingContextExt ncRef = NamingContextExtHelper.narrow(objRef);

            String name = "Hello";
            NameComponent path[] = ncRef.to_name(name);
            ncRef.rebind(path, ref);

            System.out.println("✅ HelloWorldServer prêt et en attente...");

            // Boucle d'attente (le serveur reste actif)
            orb.run();

        } catch (Exception e) {
            System.err.println("❌ ERREUR : " + e);
            e.printStackTrace(System.out);
        }
    }
}
