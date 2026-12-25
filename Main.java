package com.warehouse.app;

import com.warehouse.repository.MovementRepository;
import com.warehouse.service.CsvImporter;
import com.warehouse.model.Movement;
import java.nio.file.Path;

public class Main {
    private static final MovementRepository repository=new MovementRepository();
    public static void main(String[] args) {
        if(args.length==0) { usage(); return; }
        try {
            switch(args[0].toLowerCase()) {
                case "import" -> {
                    if(args.length<2) throw new IllegalArgumentException("Provide CSV path");
                    var rows=new CsvImporter().read(Path.of(args[1]));
                    System.out.println("Validated rows: "+rows.size());
                    System.out.println("Inserted rows: "+repository.importAll(rows));
                }
                case "list" -> { for(Movement m:repository.findAll()) System.out.println(m); System.out.println("Total records: "+repository.count()); }
                case "add" -> {
                    if(args.length!=6) throw new IllegalArgumentException("add <movementId> <sku> <in|out> <quantity> <warehouse>");
                    repository.save(new Movement(args[1],new com.warehouse.model.Item(args[2]),Movement.Direction.from(args[3]),Integer.parseInt(args[4]),args[5]));
                    System.out.println("Record inserted.");
                }
                case "update" -> { if(args.length!=3) throw new IllegalArgumentException("update <movementId> <newQuantity>"); System.out.println(repository.updateQuantity(args[1],Integer.parseInt(args[2]))?"Record updated.":"Movement not found."); }
                case "delete" -> { if(args.length!=2) throw new IllegalArgumentException("delete <movementId>"); System.out.println(repository.delete(args[1])?"Record deleted.":"Movement not found."); }
                default -> usage();
            }
        } catch(Exception e) { System.err.println("ERROR: "+e.getMessage()); System.exit(1); }
    }
    private static void usage() {
        System.out.println("Warehouse Management CLI\nCommands:\n  import <csv-path>\n  list\n  add <movementId> <sku> <in|out> <quantity> <warehouse>\n  update <movementId> <newQuantity>\n  delete <movementId>");
    }
}
