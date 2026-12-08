/*
   Licensed to the Apache Software Foundation (ASF) under one or more
   contributor license agreements.  See the NOTICE file distributed with
   this work for additional information regarding copyright ownership.
   The ASF licenses this file to You under the Apache License, Version 2.0
   (the "License"); you may not use this file except in compliance with
   the License.  You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
*/
var showControllersOnly = false;
var seriesFilter = "";
var filtersOnlySampleSeries = true;

/*
 * Add header in statistics table to group metrics by category
 * format
 *
 */
function summaryTableHeader(header) {
    var newRow = header.insertRow(-1);
    newRow.className = "tablesorter-no-sort";
    var cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Requests";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 3;
    cell.innerHTML = "Executions";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 7;
    cell.innerHTML = "Response Times (ms)";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Throughput";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 2;
    cell.innerHTML = "Network (KB/sec)";
    newRow.appendChild(cell);
}

/*
 * Populates the table identified by id parameter with the specified data and
 * format
 *
 */
function createTable(table, info, formatter, defaultSorts, seriesIndex, headerCreator) {
    var tableRef = table[0];

    // Create header and populate it with data.titles array
    var header = tableRef.createTHead();

    // Call callback is available
    if(headerCreator) {
        headerCreator(header);
    }

    var newRow = header.insertRow(-1);
    for (var index = 0; index < info.titles.length; index++) {
        var cell = document.createElement('th');
        cell.innerHTML = info.titles[index];
        newRow.appendChild(cell);
    }

    var tBody;

    // Create overall body if defined
    if(info.overall){
        tBody = document.createElement('tbody');
        tBody.className = "tablesorter-no-sort";
        tableRef.appendChild(tBody);
        var newRow = tBody.insertRow(-1);
        var data = info.overall.data;
        for(var index=0;index < data.length; index++){
            var cell = newRow.insertCell(-1);
            cell.innerHTML = formatter ? formatter(index, data[index]): data[index];
        }
    }

    // Create regular body
    tBody = document.createElement('tbody');
    tableRef.appendChild(tBody);

    var regexp;
    if(seriesFilter) {
        regexp = new RegExp(seriesFilter, 'i');
    }
    // Populate body with data.items array
    for(var index=0; index < info.items.length; index++){
        var item = info.items[index];
        if((!regexp || filtersOnlySampleSeries && !info.supportsControllersDiscrimination || regexp.test(item.data[seriesIndex]))
                &&
                (!showControllersOnly || !info.supportsControllersDiscrimination || item.isController)){
            if(item.data.length > 0) {
                var newRow = tBody.insertRow(-1);
                for(var col=0; col < item.data.length; col++){
                    var cell = newRow.insertCell(-1);
                    cell.innerHTML = formatter ? formatter(col, item.data[col]) : item.data[col];
                }
            }
        }
    }

    // Add support of columns sort
    table.tablesorter({sortList : defaultSorts});
}

$(document).ready(function() {

    // Customize table sorter default options
    $.extend( $.tablesorter.defaults, {
        theme: 'blue',
        cssInfoBlock: "tablesorter-no-sort",
        widthFixed: true,
        widgets: ['zebra']
    });

    var data = {"OkPercent": 99.15039768618945, "KoPercent": 0.8496023138105567};
    var dataset = [
        {
            "label" : "FAIL",
            "data" : data.KoPercent,
            "color" : "#FF6347"
        },
        {
            "label" : "PASS",
            "data" : data.OkPercent,
            "color" : "#9ACD32"
        }];
    $.plot($("#flot-requests-summary"), dataset, {
        series : {
            pie : {
                show : true,
                radius : 1,
                label : {
                    show : true,
                    radius : 3 / 4,
                    formatter : function(label, series) {
                        return '<div style="font-size:8pt;text-align:center;padding:2px;color:white;">'
                            + label
                            + '<br/>'
                            + Math.round10(series.percent, -2)
                            + '%</div>';
                    },
                    background : {
                        opacity : 0.5,
                        color : '#000'
                    }
                }
            }
        },
        legend : {
            show : true
        }
    });

    // Creates APDEX table
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [0.9890636297903109, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [1.0, 500, 1500, "Bakiye Sorgula"], "isController": false}, {"data": [0.0, 500, 1500, "Kontrol: D bakiyesi"], "isController": false}, {"data": [0.5, 500, 1500, "Hesap A olustur (yatirma testi, 1000)"], "isController": false}, {"data": [0.9488448844884488, 500, 1500, "Transfer D -> C (1 TL)"], "isController": false}, {"data": [1.0, 500, 1500, "Sayaci sifirla"], "isController": false}, {"data": [1.0, 500, 1500, "Hesap C olustur (transfer, 100000)"], "isController": false}, {"data": [1.0, 500, 1500, "Hesap D olustur (transfer, 100000)"], "isController": false}, {"data": [0.997229916897507, 500, 1500, "Para Yatir (1 TL)"], "isController": false}, {"data": [0.9659090909090909, 500, 1500, "Transfer C -> D (1 TL)"], "isController": false}, {"data": [1.0, 500, 1500, "Kontrol: C bakiyesi"], "isController": false}, {"data": [0.0, 500, 1500, "Kontrol: A bakiyesi"], "isController": false}]}, function(index, item){
        switch(index){
            case 0:
                item = item.toFixed(3);
                break;
            case 1:
            case 2:
                item = formatDuration(item);
                break;
        }
        return item;
    }, [[0, 0]], 3);

    // Create statistics table
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 5532, 47, 0.8496023138105567, 133.9708966015906, 45, 910, 121.0, 169.0, 222.0, 314.0, 59.64163270586714, 50.76109840950255, 12.09585006104858], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["Bakiye Sorgula", 2137, 0, 0.0, 127.52971455311153, 82, 442, 118.0, 156.0, 205.0999999999999, 269.6199999999999, 36.36518335744066, 31.697359184888963, 6.10821439207011], "isController": false}, {"data": ["Kontrol: D bakiyesi", 1, 1, 100.0, 102.0, 102, 102, 102.0, 102.0, 102.0, 102.0, 9.803921568627452, 8.568857230392158, 1.6467524509803924], "isController": false}, {"data": ["Hesap A olustur (yatirma testi, 1000)", 1, 0, 0.0, 910.0, 910, 910, 910.0, 910.0, 910.0, 910.0, 1.098901098901099, 0.9690504807692307, 0.2715058379120879], "isController": false}, {"data": ["Transfer D -> C (1 TL)", 606, 29, 4.785478547854786, 140.2590759075908, 88, 780, 124.0, 182.0, 223.19999999999982, 620.599999999999, 20.799725416166122, 16.12114134631886, 5.260868049596705], "isController": false}, {"data": ["Sayaci sifirla", 1, 0, 0.0, 45.0, 45, 45, 45.0, 45.0, 45.0, 45.0, 22.22222222222222, 0.0, 0.0], "isController": false}, {"data": ["Hesap C olustur (transfer, 100000)", 1, 0, 0.0, 182.0, 182, 182, 182.0, 182.0, 182.0, 182.0, 5.4945054945054945, 4.839886675824176, 1.3682606456043955], "isController": false}, {"data": ["Hesap D olustur (transfer, 100000)", 1, 0, 0.0, 170.0, 170, 170, 170.0, 170.0, 170.0, 170.0, 5.88235294117647, 5.215992647058823, 1.46484375], "isController": false}, {"data": ["Para Yatir (1 TL)", 2166, 0, 0.0, 134.9801477377655, 84, 654, 121.0, 173.0, 232.6500000000001, 425.27999999999884, 36.35631199959716, 31.794758516289843, 7.597901140540813], "isController": false}, {"data": ["Transfer C -> D (1 TL)", 616, 16, 2.5974025974025974, 145.27597402597394, 88, 772, 127.0, 202.0, 251.5999999999999, 611.5800000000011, 20.669060161728684, 15.98494829589303, 5.227818927624735], "isController": false}, {"data": ["Kontrol: C bakiyesi", 1, 0, 0.0, 113.0, 113, 113, 113.0, 113.0, 113.0, 113.0, 8.849557522123893, 7.700152101769912, 1.4864491150442478], "isController": false}, {"data": ["Kontrol: A bakiyesi", 1, 1, 100.0, 220.0, 220, 220, 220.0, 220.0, 220.0, 220.0, 4.545454545454545, 4.00390625, 0.7634943181818182], "isController": false}]}, function(index, item){
        switch(index){
            // Errors pct
            case 3:
                item = item.toFixed(2) + '%';
                break;
            // Mean
            case 4:
            // Mean
            case 7:
            // Median
            case 8:
            // Percentile 1
            case 9:
            // Percentile 2
            case 10:
            // Percentile 3
            case 11:
            // Throughput
            case 12:
            // Kbytes/s
            case 13:
            // Sent Kbytes/s
                item = item.toFixed(2);
                break;
        }
        return item;
    }, [[0, 0]], 0, summaryTableHeader);

    // Create error table
    createTable($("#errorsTable"), {"supportsControllersDiscrimination": false, "titles": ["Type of error", "Number of errors", "% in errors", "% in all samples"], "items": [{"data": ["500/Internal Server Error", 45, 95.74468085106383, 0.8134490238611713], "isController": false}, {"data": ["KAYIP GUNCELLEME: beklenen=3166.0 gercek=2797.0", 1, 2.127659574468085, 0.018076644974692697], "isController": false}, {"data": ["TUTARSIZLIK: C+D=199992.0 beklenen=200000", 1, 2.127659574468085, 0.018076644974692697], "isController": false}]}, function(index, item){
        switch(index){
            case 2:
            case 3:
                item = item.toFixed(2) + '%';
                break;
        }
        return item;
    }, [[1, 1]]);

        // Create top5 errors by sampler
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 5532, 47, "500/Internal Server Error", 45, "KAYIP GUNCELLEME: beklenen=3166.0 gercek=2797.0", 1, "TUTARSIZLIK: C+D=199992.0 beklenen=200000", 1, "", "", "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": ["Kontrol: D bakiyesi", 1, 1, "TUTARSIZLIK: C+D=199992.0 beklenen=200000", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": ["Transfer D -> C (1 TL)", 606, 29, "500/Internal Server Error", 29, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": ["Transfer C -> D (1 TL)", 616, 16, "500/Internal Server Error", 16, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": ["Kontrol: A bakiyesi", 1, 1, "KAYIP GUNCELLEME: beklenen=3166.0 gercek=2797.0", 1, "", "", "", "", "", "", "", ""], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
