import { NativeModules } from 'react-native';

const { LocationModule } = NativeModules;

export interface Place {
    id: string;
    name: string;
    latitude: number;
    longitude: number;
    distance: string;
}

export const getNearbyPlaces = async (): Promise<Place[]> => {
    try {
        const places = await LocationModule.getNearbyPlaces();
        return places;
    } catch (error) {
        throw error;
    }
};
