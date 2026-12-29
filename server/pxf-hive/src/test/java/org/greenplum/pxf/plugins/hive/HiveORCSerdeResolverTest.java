package org.greenplum.pxf.plugins.hive;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.hive.serde.serdeConstants;
import org.greenplum.pxf.api.io.DataType;
import org.greenplum.pxf.api.model.RequestContext;
import org.greenplum.pxf.api.utilities.ColumnDescriptor;
import org.greenplum.pxf.api.utilities.SpringContext;
import org.greenplum.pxf.plugins.hive.utilities.HiveUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class HiveORCSerdeResolverTest {

    private static final String SERDE_CLASS_NAME = "org.apache.hadoop.hive.ql.io.orc.OrcSerde";
    private static final String COL_TYPE_NESTED_STRUCTS =
            "array<struct<name:string,value:string,object_list:array<struct<name:string,attributes:map<string,string>>>>>";
    private static final String COL_TYPE_STRUCT_WITH_MAP = "struct<attributes:map<string,int>,id:int>";
    private final HiveUtilities mockHiveUtilities = mock(HiveUtilities.class);
    private Properties properties;
    private List<ColumnDescriptor> columnDescriptors;
    private RequestContext context;

    @BeforeEach
    public void setup() {
        properties = new Properties();
        properties.put(serdeConstants.SERIALIZATION_LIB, SERDE_CLASS_NAME);
        columnDescriptors = new ArrayList<>();
        context = new RequestContext();
        context.setConfiguration(new Configuration());
    }

    @Test
    public void testNestedStructsInArray() {
        try (MockedStatic<SpringContext> mocked = mockStatic(SpringContext.class)) {
            mocked.when(() -> SpringContext.getBean(HiveUtilities.class)).thenReturn(mockHiveUtilities);
            when(mockHiveUtilities.toCompatibleHiveType(any(), any())).thenReturn("text:int:text:double");
            properties.put(serdeConstants.LIST_COLUMN_TYPES, "string:int:" + COL_TYPE_NESTED_STRUCTS + ":double");
            columnDescriptors.add(new ColumnDescriptor("code", DataType.TEXT.getOID(), 0, "text", null));
            columnDescriptors.add(new ColumnDescriptor("type", DataType.INTEGER.getOID(), 1, "int4", null));
            columnDescriptors.add(new ColumnDescriptor("properties", DataType.TEXT.getOID(), 2, "text", null));
            columnDescriptors.add(new ColumnDescriptor("weight", DataType.FLOAT8.getOID(), 3, "float8", null));

            initResolver(Arrays.asList(0, 1, 2, 3));

            assertThat(properties.getProperty(serdeConstants.LIST_COLUMN_TYPES))
                    .isEqualTo("string,int," + COL_TYPE_NESTED_STRUCTS + ",double");
        }

    }

    @Test
    public void testStructWithMapField() {
        try (MockedStatic<SpringContext> mocked = mockStatic(SpringContext.class)) {
            mocked.when(() -> SpringContext.getBean(HiveUtilities.class)).thenReturn(mockHiveUtilities);
            when(mockHiveUtilities.toCompatibleHiveType(any(), any())).thenReturn("text:text");

            properties.put(serdeConstants.LIST_COLUMN_TYPES, COL_TYPE_STRUCT_WITH_MAP + ":string");
            columnDescriptors.add(new ColumnDescriptor("properties", DataType.TEXT.getOID(), 0, "text", null));
            columnDescriptors.add(new ColumnDescriptor("name", DataType.TEXT.getOID(), 1, "text", null));

            initResolver(Arrays.asList(0, 1));

            assertThat(properties.getProperty(serdeConstants.LIST_COLUMN_TYPES))
                    .isEqualTo(COL_TYPE_STRUCT_WITH_MAP + ",string");
        }

    }

    private void initResolver(List<Integer> hiveIndexes) {
        context.setMetadata(new HiveMetadata(properties, null, hiveIndexes));
        context.setTupleDescription(columnDescriptors);
        HiveORCSerdeResolver resolver = new HiveORCSerdeResolver();
        resolver.setRequestContext(context);
        resolver.afterPropertiesSet();
    }
}
