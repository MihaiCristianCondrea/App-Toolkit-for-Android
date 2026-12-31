# Feature priorities: App Toolkit marketing

Which tools to show first. The **Screen** column is the id in the UI kit: open `screen.html?id=<id>` in `marketing/ui`, or mount it with the state in brackets.

## Lead with these

Each of them has its own store listing, because people search for it by name.

| Tool                 | Screen                                               | Why it leads                                      |
|----------------------|------------------------------------------------------|---------------------------------------------------|
| Decision Wheel       | `play` (`activeToolId: "decision_wheel"`)            | The most playful tool, and it moves               |
| Water Eject          | `quick-tools` (`activeToolId: "water_eject"`)        | It answers a problem people have right now        |
| Ruler and Protractor | `numbers` (`activeSheet: "ruler"` or `"protractor"`) | A phone turns into the tool: clear at one glance  |
| Unit Converter       | `numbers` (`activeSheet: "unit_converter"`)          | Needed often, and the answer shows while you type |
| Tip & Bill Splitter  | `numbers` (`activeSheet: "bill_splitter"`)           | A story everyone knows: dinner with friends       |

## Show these next to them

| Tool                                | Screen                                                                 | Angle                                |
|-------------------------------------|------------------------------------------------------------------------|--------------------------------------|
| The three tabs                      | `quick-tools`, `numbers`, `play`                                       | Many small tools in one place        |
| Compass and Bubble Level            | `quick-tools` (`activeToolId: "compass"`, `"bubble_level"`)            | Live sensors that react to your hand |
| Flash Dimmer and Morse & SOS        | `quick-tools` (`activeToolId: "flash_dimmer"`, `"morse_sos"`)          | More than an on and off switch       |
| Random Number, Coin Flip, Dice Roll | `play` (`activeToolId: "random_number"`, `"coin_flip"`, `"dice_roll"`) | More ways to let chance decide       |

## For detail

Counter, Digit Counter, Reaction Test, Breathe, Bell, Material Colors and the Quick Settings tiles. They belong in a walkthrough or a listing's text, not in a headline.
