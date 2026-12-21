// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
import java.util.Locale;
final class Place {
    static final Place DEFAULT=new Place(49.81758,15.47416,"Golčův Jeníkov");
    final double lat,lon;
    final String name;
    Place(double lat,double lon,String name){
        if(!Double.isFinite(lat)||!Double.isFinite(lon)||Math.abs(lat)>90||Math.abs(lon)>180)
            throw new IllegalArgumentException();
        this.lat=lat;this.lon=lon;this.name=name.replace('\n',' ').trim();
    }
    String coords(){return String.format(Locale.US,"%.5f, %.5f",lat,lon);}
    public String toString(){return (name.isEmpty()?"":name+" · ")+coords();}
    static Place parse(String input,String label){
        String clean=input.trim();
        if(clean.startsWith(",")||clean.endsWith(",")||clean.contains(",,"))throw new IllegalArgumentException();
        String[] parts=clean.split("[,;\\s]+");
        if(parts.length!=2)throw new IllegalArgumentException();
        return new Place(Double.parseDouble(parts[0]),Double.parseDouble(parts[1]),label);
    }
    boolean matches(boolean mock,double y,double x,long t,long start,long now){
        return mock && t>=start && t<=now && now-t<=10000000000L
            && Math.abs(y-lat)<0.00001 && Math.abs(x-lon)<0.00001;
    }
}
