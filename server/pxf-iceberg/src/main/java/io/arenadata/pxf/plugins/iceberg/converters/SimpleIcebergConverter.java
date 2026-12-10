package io.arenadata.pxf.plugins.iceberg.converters;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.iceberg.types.Type;
import org.greenplum.pxf.api.io.DataType;

import java.util.function.Function;

@RequiredArgsConstructor
@Getter
@Builder
public class SimpleIcebergConverter<V> implements IcebergConverter<V> {

    private final Type icebergType;
    private final DataType greengageType;
    private final Function<String, V> icebergConverterFunction;
    private final Function<Object, Object> greengageConverterFunction;
    private final Function<? super V, ?> pushdownConverterFunction;

    public SimpleIcebergConverter(Type icebergType, DataType greengageType, Function<String, V> icebergConverterFunction) {
        this(icebergType, greengageType, icebergConverterFunction, Function.identity());
    }

    public SimpleIcebergConverter(Type icebergType, DataType greengageType, Function<String, V> icebergConverterFunction,
                                  Function<Object, Object> greengageConverterFunction) {
        this(icebergType, greengageType, icebergConverterFunction, greengageConverterFunction, Function.identity());
    }

    public SimpleIcebergConverter<V> withPushdownConverter(Function<? super V, ?> pushdownConverterFunction) {
        return new SimpleIcebergConverter<>(icebergType, greengageType, icebergConverterFunction,
                greengageConverterFunction, pushdownConverterFunction);
    }

    @Override
    public V convertFromGreengageToIceberg(Object input) {
        return input != null ? icebergConverterFunction.apply(input.toString()) : null;
    }

    @Override
    public Object convertFromGreengageForPushdown(Object input) {
        V value = convertFromGreengageToIceberg(input);
        return value != null ? pushdownConverterFunction.apply(value) : null;
    }

    @Override
    public Object convertFromIcebergToGreengage(Object input) {
        return input != null ? greengageConverterFunction.apply(input) : null;
    }
}
