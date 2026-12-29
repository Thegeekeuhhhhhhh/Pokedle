// Regenerates app/src/main/res/raw/data.json from PokeAPI's published CSV tables.
// Usage (Node 18+): node misc/fetch_poke_data.js
const fs = require('fs');
const path = require('path');

const BASE = 'https://raw.githubusercontent.com/PokeAPI/pokeapi/master/data/v2/csv/';
const OUTPUT = path.join(__dirname, '../app/src/main/res/raw/data.json');
const FRENCH = '5';
const ENGLISH = '9';

function parseCsv(text) {
    const rows = [];
    let row = [], field = '', quoted = false;
    for (let i = 0; i < text.length; i++) {
        const c = text[i];
        if (quoted) {
            if (c === '"' && text[i + 1] === '"') { field += '"'; i++; }
            else if (c === '"') quoted = false;
            else field += c;
        } else if (c === '"') quoted = true;
        else if (c === ',') { row.push(field); field = ''; }
        else if (c === '\n') { row.push(field); rows.push(row); row = []; field = ''; }
        else if (c !== '\r') field += c;
    }
    if (field || row.length) { row.push(field); rows.push(row); }
    const [header, ...body] = rows;
    return body.map((r) => Object.fromEntries(header.map((h, i) => [h, r[i]])));
}

async function table(name) {
    const res = await fetch(`${BASE}${name}.csv`);
    if (!res.ok) throw new Error(`${name}: HTTP ${res.status}`);
    return parseCsv(await res.text());
}

async function main() {
    const [species, names, pokemon, pokemonTypes, types, colors, habitats] = await Promise.all(
        ['pokemon_species', 'pokemon_species_names', 'pokemon', 'pokemon_types', 'types',
            'pokemon_colors', 'pokemon_habitats'].map(table)
    );
    const byId = (rows) => new Map(rows.map((r) => [r.id, r]));
    const speciesById = byId(species);
    const typeById = byId(types);
    const colorById = byId(colors);
    const habitatById = byId(habitats);
    const defaultForm = new Map(
        pokemon.filter((p) => p.is_default === '1').map((p) => [p.species_id, p])
    );
    const nameOf = new Map(names.map((n) => [`${n.pokemon_species_id}/${n.local_language_id}`, n.name]));
    const typeOf = new Map(
        pokemonTypes.map((t) => [`${t.pokemon_id}/${t.slot}`, typeById.get(t.type_id).identifier])
    );

    // Walk up the evolution chain, so that branching evolutions share the same stage.
    const stage = (s) => {
        const parent = speciesById.get(s.evolves_from_species_id);
        return parent ? stage(parent) + 1 : 1;
    };

    const data = species.map((s) => {
        const form = defaultForm.get(s.id);
        const name = nameOf.get(`${s.id}/${ENGLISH}`);
        return {
            id: Number(s.id),
            name,
            french_name: nameOf.get(`${s.id}/${FRENCH}`) ?? name,
            type1: typeOf.get(`${form.id}/1`),
            type2: typeOf.get(`${form.id}/2`) ?? null,
            habitat: habitatById.get(s.habitat_id)?.identifier ?? null,
            color: colorById.get(s.color_id).identifier,
            generation: Number(s.generation_id),
            evolution_stage: stage(s),
            height: Number(form.height), // decimetres
            weight: Number(form.weight), // hectograms
        };
    }).sort((a, b) => a.id - b.id);

    fs.writeFileSync(OUTPUT, `[\n${data.map((d) => JSON.stringify(d)).join(',\n')}\n]\n`);
    console.log(`Wrote ${data.length} species`);
}

main().catch((e) => { console.error(e); process.exit(1); });
