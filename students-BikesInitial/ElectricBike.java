
import java.util.List;


    /**
     * Model the common elements of an Electric bike (EB) that operates 
     * within the simulation, moving towards a target and potentially recharging.
     * * @author David J. Barnes and Michael Kölling
     * @author DP classes 
     * @version 2026.10.13
     */
    public class ElectricBike 
    {
        private String idBike;
        private EBCompany company;
        private Location location;
        private Location targetLocation;
        private int idleCount;
        private int batteryCapacity; // asumiendo que esto va del 0-100, igual que battery level, se calculará a partir de de la formula (blevel / bcap) * 100
        private int batteryLevel;
        private int wsCharged;
        private boolean reachedTarget;
        private int numPasos;
        private int chargesCount;
        private int chargestCost; // indica el coste total de las recargas que ha realizado la bicicleta. El 
                                    //coste de cada recarga se calcula como los wh cargados por el coste de la recarga 
                                        //tarifa del dock). 
                                            //docks, colección con
        private List<Dock> docks; // nos lo han dado con list en vez de arraylist?
        private BikeStation rechargingLocation;
        


        /**
         * Constructor of class ElectricBike.
         * @param company The EB's operating company. Must not be null.
         * @param location The EB's starting {@link Location}. Must not be null.
         * @param targetLocation The EB's final destination {@link Location}. Must not be null.
         * @param id The identificator of the bike.
         * @param batteryCapacity The maximum capacity of the battery.
         * @throws NullPointerException If company, location, or targetLocation is null.
         */
        public ElectricBike(EBCompany company, Location location, Location targetLocation, String id, int batteryCapacity, boolean reachedTarged)
        {
            this.company=company;
            this.location=location;
            this.targetLocation=targetLocation;
            this.idBike= id;
            this.batteryCapacity=batteryCapacity;
            this.reachedTarget = reachedTarged;
            this.numPasos = 0;
        }

        /**
         * @return The id of the electric bike.
         */
        public String getIdBike()
        {
            return idBike;    
        }

        public void setIdBike(String idBike){
            this.idBike =  idBike;
        }

        /**
         * Set the current location.
         * @param location Where it is. Must not be null.
         * @throws NullPointerException If location is null.
         */
        public void setLocation(Location location)
        {
            this.location=location;
        }

        /**
         * Get the final target location.
         * @return Where this bike is ultimately headed.
         */
        public Location getTargetLocation()
        {
            return targetLocation;    
        }

        public void setTargedLocation(Location targetLocation){
            this.targetLocation = targetLocation;
        }

        /**
         * Get the temporary recharging location.
         * @return The {@link Location} of the next {@link BikeStation} to visit, or null if no recharge is planned.
         */
        public Location getRechargingLocation()
        {
            return rechargingLocation.getLocation();
        }

        public int getBatteryCapacity(){
            return batteryCapacity;
        }

        public int getWsCharged(){
            return wsCharged;
        }

        public int getBatteryLevel(){
            return batteryLevel;
        }

        public void setBatteryCapacity(int batteryCap){
            batteryCapacity = batteryCap;
        }

        public void setBatteryLevel(int batteryLev){
            batteryLevel = batteryLev;
        }

        public void addWsCharged(int ws){
            wsCharged += ws;
        }

        public void setCompany(EBCompany company){
            this.company = company;
        }

        public void addChargesCount(){
            chargesCount ++;
        }

        /**
         * Set the required final target location.
         * @param location Where to go. Must not be null.
         * @throws NullPointerException If location is null.
        */

        public void setRechargingLocation(BikeStation location)
        {
            rechargingLocation = location;
        }

        /**
         * Calculates the optimal route for the bike. 
         * If there isn't enough battery to reach the target, it attempts to find an intermediate 
         * {@link BikeStation} and sets it as the {@code rechargingLocation}.
        */

        public List<Dock> getDocks() {
            return docks;
        }

        public void calculateRoute() {
            

            if (enoughBattery()) {
                setRechargingLocation(null);
            } else {
                int menorDistanciaTotal = 20;
                BikeStation mejorEstacion = null;

                for (BikeStation estacion : company.getBikeStations()) {
                    Location locEstacion = estacion.getLocation();
                    int distAEstacion = location.distance(locEstacion);
                    
    
                    if ((batteryLevel / 5) >= distAEstacion) {
                        int distEstacionATarget = locEstacion.distance(targetLocation);
                        int distTotal = distAEstacion + distEstacionATarget;
                        
                        if (distTotal < menorDistanciaTotal) {
                            menorDistanciaTotal = distTotal;
                            mejorEstacion = estacion;
                        }
                    }
                }
    
                setRechargingLocation(mejorEstacion); // null si no encuentra
            }
        }

        /**
         * Gets a string representation of the planned route, including the recharging stop if one exists.
         * @return A string showing the route: {@code currentLocation -> [rechargingLocation ->] targetLocation}.
         */
        public String getStringRoute(ElectricBike eb)
        {
            int x = eb.location.getX();
            int y = eb.location.getY();
            int rechX = eb.rechargingLocation.getLocation().getX();
            int rechY = eb.rechargingLocation.getLocation().getY();
            int targX = eb.targetLocation.getX();
            int targY = eb.targetLocation.getY();

            String route =  x + ", " + y + " -> " + rechX + ", " + rechY + " -> " + targX + ", " + targY;
            return route;
        } 

        public boolean enoughBattery(   )
        {
            int totalDistancia = distanceToTheTargetLocation(targetLocation);
           // 5 wh por cada paso que da al moverse por la ciudad.
            return (batteryLevel/5) >= totalDistancia;
        }

        /**
         * Determines the optimal intermediate {@link BikeStation} to visit for recharging
         * if the bike cannot reach the final target directly.
         * Sets {@code rechargingLocation} to the chosen station's loc

        /**
         * Get the Manhattan-like distance to the final target location from the current location.
         *  If Point A is at (2, 3) and Point B is at (5, 7), the Manhattan distance is |2 - 5| + |3 - 7| = 3 + 4 = 7 units.
         * @return The distance to the target location.
        */

        public int distanceToTheTargetLocation(Location L)
        { // pide usar metodo distance de location.
            return location.distance(L);
        }


        public void recharge(BikeStation bikeStation) // 
        {
            Dock dockLibre = bikeStation.getFreeDock();
            if (dockLibre != null){
                
                float precio = dockLibre.recharge(this); // nos referenciamos a nosotros así? esto recarga la bici y devuelve precio
                // preguntar si la recarga se tiene que hacer aqui
                this.chargestCost += precio;

                bikeStation.addDock(dockLibre);
                
                /*  battery level = (blevel / bcap) * 100
                int sumaBateria = batteryCapacity - batteryLevel;
                wsCharged += sumaBateria; // suma de w

                int porcentajeCargado = (wsCharged/batteryCapacity) * 100;
                batteryLevel += porcentajeCargado;
                */ // esto lo he cambiado a dock -> recharge (es una de las preguntas)

                addChargesCount();
                calculateRoute();
            }

        } 

        public int getNumPasos(){
            return numPasos;
        }

        public void act(   )
        {

            calculateRoute();



            Location next = getTargetLocation();
            if (location == next){
                idleCount += 1;
            }
            else{
                
                location = location.nextLocation(location);
                numPasos +=1;

                
                if (next == targetLocation){
                    reachedTarget = true;
                    location = next; // ns si es necesario 
                }
                else if(next == rechargingLocation.getLocation()){
                    recharge(rechargingLocation);
                }
            }
        }

        /**
         * Reduces the battery level by the cost of one movement step (defined in {@link EBCompany#MOVINGCOST}).
         * Ensures the battery level does not go below zero.
         */
        public void reduceBatteryLevel(){
            if(this.batteryLevel>4){
                this.batteryLevel=-5;
            }

        }

        /**
         * Returns a detailed string representation of the electric bike.
         * @return A string containing the bike's name, plate, battery info, charge counts, costs, idle count, and route.
         */
        @Override
        
        public String toString(){
            String s = "ID bici: " + idBike + " Batería: " + batteryCapacity +  " Cargado: " + batteryLevel + " Coste: " + chargestCost + " Idle Amount: " + idleCount + " Route: " + getStringRoute(this);
            return s;
        }

    
    }
