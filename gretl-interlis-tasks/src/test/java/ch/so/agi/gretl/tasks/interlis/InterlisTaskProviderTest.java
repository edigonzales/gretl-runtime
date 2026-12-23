package ch.so.agi.gretl.tasks.interlis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ch.so.agi.gretl.tasks.interlis.formats.CsvExportOperation;

import ch.so.agi.gretl.runtime.runner.OperationRegistry;
import org.junit.jupiter.api.Test;

class InterlisTaskProviderTest {
    @Test
    void csvExportRequiresExactlyOneSource() {
        var op = CsvExportOperation.type();
        for (String conflict : java.util.List.of("missing", "tableName", "schemaName", "attributes")) {
            var builder = op.builderFactory().get();
            for (var field : op.inputs()) {
                Object value = switch (field.name()) {
                    case "database" -> "db";
                    case "dataFile" -> "out.csv";
                    case "sqlFile" -> conflict.equals("missing") ? null : "query.sql";
                    case "attributes" -> conflict.equals("attributes") ? java.util.List.of("id") : null;
                    default -> field.name().equals(conflict) ? "colors" : null;
                };
                if (value != null) assign(field, builder, value);
            }
            var error = assertThrows(IllegalArgumentException.class, builder::build);
            assertTrue(error.getMessage().contains("sqlFile"));
        }
    }

    private static <C, V> void assign(ch.so.agi.gretl.runtime.api.InputField<C, V> field,
            ch.so.agi.gretl.runtime.api.ConfigBuilder<C> builder, Object value) {
        field.assign().accept(builder, field.convert().apply(value));
    }

    @Test
    void serviceLoaderExposesAllFormatTasks() {
        OperationRegistry registry = OperationRegistry.load(getClass().getClassLoader());
        assertEquals(27, registry.all().size());
        assertEquals("Csv2Excel", registry.requireSymbol("Csv2Excel").symbol());
        assertEquals("CsvImport", registry.requireSymbol("CsvImport").symbol());
        assertEquals("CsvExport", registry.requireSymbol("CsvExport").symbol());
        assertEquals("JsonImport", registry.requireSymbol("JsonImport").symbol());
        assertEquals("CsvValidator", registry.requireSymbol("CsvValidator").symbol());
        assertEquals("JsonValidator", registry.requireSymbol("JsonValidator").symbol());
        assertEquals("Gpkg2Shp", registry.requireSymbol("Gpkg2Shp").symbol());
        assertEquals("GpkgImport", registry.requireSymbol("GpkgImport").symbol());
        assertEquals("GpkgExport", registry.requireSymbol("GpkgExport").symbol());
        assertEquals("GpkgValidator", registry.requireSymbol("GpkgValidator").symbol());
        assertEquals("ShpImport", registry.requireSymbol("ShpImport").symbol());
        assertEquals("ShpExport", registry.requireSymbol("ShpExport").symbol());
        assertEquals("ShpValidator", registry.requireSymbol("ShpValidator").symbol());
        assertEquals("Ili2pgImportSchema", registry.requireSymbol("Ili2pgImportSchema").symbol());
        assertEquals("Ili2pgImport", registry.requireSymbol("Ili2pgImport").symbol());
        assertEquals("Ili2pgExport", registry.requireSymbol("Ili2pgExport").symbol());
        assertEquals("Ili2pgDelete", registry.requireSymbol("Ili2pgDelete").symbol());
        assertEquals("Ili2pgReplace", registry.requireSymbol("Ili2pgReplace").symbol());
        assertEquals("Ili2pgUpdate", registry.requireSymbol("Ili2pgUpdate").symbol());
        assertEquals("Ili2pgValidate", registry.requireSymbol("Ili2pgValidate").symbol());
        assertEquals("Ili2gpkgImport", registry.requireSymbol("Ili2gpkgImport").symbol());
        assertEquals("Ili2duckdbImportSchema", registry.requireSymbol("Ili2duckdbImportSchema").symbol());
        assertEquals("Ili2duckdbImport", registry.requireSymbol("Ili2duckdbImport").symbol());
        assertEquals("Ili2duckdbExport", registry.requireSymbol("Ili2duckdbExport").symbol());
        assertEquals("Av2ch", registry.requireSymbol("Av2ch").symbol());
        assertEquals("Av2geobau", registry.requireSymbol("Av2geobau").symbol());
        assertEquals("Gpkg2Dxf", registry.requireSymbol("Gpkg2Dxf").symbol());
        var schemaFields = registry.requireSymbol("Ili2pgImportSchema").inputs().stream()
                .map(field -> field.name()).toList();
        assertTrue(schemaFields.containsAll(java.util.List.of(
                "oneGeomPerTable", "setupPgExt", "createSingleEnumTab",
                "smart2Inheritance", "sqlExtRefCols", "createTypeDiscriminator",
                "defaultSrsAuth", "dropScript", "exportTid", "baskets",
                "proxy", "validConfigFile")));
        var exportFields = registry.requireSymbol("Ili2pgExport").inputs().stream()
                .map(field -> field.name()).toList();
        assertTrue(exportFields.contains("exportModels"));
        assertTrue(registry.requireSymbol("Ili2pgImport").inputs().stream()
                .anyMatch(field -> field.name().equals("repositoryDataIds")));
    }
}
