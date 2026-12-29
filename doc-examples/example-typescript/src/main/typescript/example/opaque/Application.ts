//tag::class[]
// main.ts
import { Micronaut } from "java:io.micronaut.runtime";

export default function main(args: string[]): void {
    Micronaut.build(...args)
        .environmentPropertySource(false)
        .start();
}
//end::class[]
